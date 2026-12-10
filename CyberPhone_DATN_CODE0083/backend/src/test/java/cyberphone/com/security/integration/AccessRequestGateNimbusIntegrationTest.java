package cyberphone.com.security.integration;

import static org.junit.jupiter.api.Assertions.*;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import cyberphone.com.security.crypto.JwtRsaKeyRing;
import cyberphone.com.security.crypto.NimbusRs256JwtVerifier;
import cyberphone.com.security.decision.AccessSessionGuardPolicy;

/** REAL Nimbus integration JUnit source, NOT_RUN until Maven repository is available. */
final class AccessRequestGateNimbusIntegrationTest {
    static final Instant NOW = Instant.parse("2026-11-19T07:00:00Z");
    static final UUID SID = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa");
    KeyPair access, refresh;
    AccessRequestGate.TokenProofProvider verifier;
    AtomicInteger reads;
    @BeforeEach void setup() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        access=gen.generateKeyPair();refresh=gen.generateKeyPair();
        var ring = new JwtRsaKeyRing(Map.of("access-key",(RSAPublicKey)access.getPublic()),
                Map.of("refresh-key",(RSAPublicKey)refresh.getPublic()));
        verifier=new NimbusAccessTokenProofProvider(
                new NimbusRs256JwtVerifier(ring,"cyberphone-dev","cyberphone-spa"));
        reads=new AtomicInteger();
    }
    String jwt(KeyPair pair,String kid,String typ,int rv,Instant exp) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder().subject("42")
          .issuer("cyberphone-dev").audience("cyberphone-spa")
          .jwtID(UUID.randomUUID().toString()).issueTime(Date.from(NOW.minusSeconds(30)))
          .expirationTime(Date.from(exp)).claim("sid",SID.toString())
          .claim("typ",typ).claim("role_version",rv).build();
        SignedJWT signed = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256)
                .type(JOSEObjectType.JWT).keyID(kid).build(),claims);
        signed.sign(new RSASSASigner(pair.getPrivate()));return signed.serialize();
    }
    AccessRequestGate gate(int currentVersion,boolean revoked) {
        return new AccessRequestGate(verifier,(sid,user)->{
            reads.incrementAndGet();
            return new AccessSessionGuardPolicy.GuardSnapshot(
                SID,42L,NOW.plusSeconds(3000),revoked,true,currentVersion);
        },"cyberphone-dev","cyberphone-spa");
    }
    @Test void validSignedAccessMustContinueToRbacNotGrantHttpSuccess() throws Exception {
        var result=gate(7,false).evaluate(jwt(access,"access-key","access",7,NOW.plusSeconds(300)),NOW);
        assertEquals(AccessRequestGate.Outcome.ELIGIBLE_FOR_RBAC,result.outcome());
        assertEquals(42L,result.principal().userId());assertEquals(1,reads.get());
        assertEquals(0,result.httpStatusOrZero());
    }
    @Test void wrongPrivateKeyNeverLoadsSession() throws Exception {
        var result=gate(7,false).evaluate(jwt(refresh,"access-key","access",7,NOW.plusSeconds(300)),NOW);
        assertEquals(AccessRequestGate.Outcome.DENY_401,result.outcome());assertEquals(0,reads.get());
    }
    @Test void refreshPurposeNeverLoadsAccessSession() throws Exception {
        var result=gate(7,false).evaluate(jwt(refresh,"refresh-key","refresh",7,NOW.plusSeconds(300)),NOW);
        assertEquals(AccessRequestGate.Outcome.DENY_401,result.outcome());assertEquals(0,reads.get());
    }
    @Test void signedExpiredAccessNeverLoadsSession() throws Exception {
        var result=gate(7,false).evaluate(jwt(access,"access-key","access",7,NOW.minusSeconds(1)),NOW);
        assertEquals(AccessRequestGate.Outcome.DENY_401,result.outcome());assertEquals(0,reads.get());
    }
    @Test void roleVersionChangeBlocksRbacHandoff() throws Exception {
        var result=gate(8,false).evaluate(jwt(access,"access-key","access",7,NOW.plusSeconds(300)),NOW);
        assertEquals(AccessRequestGate.Outcome.DENY_401,result.outcome());assertEquals(1,reads.get());
    }
    @Test void revokedSessionBlocksRbacHandoff() throws Exception {
        var result=gate(7,true).evaluate(jwt(access,"access-key","access",7,NOW.plusSeconds(300)),NOW);
        assertEquals(AccessRequestGate.Outcome.DENY_401,result.outcome());assertEquals(1,reads.get());
    }
}
