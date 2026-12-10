package cyberphone.com.security.crypto;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** REAL NIMBUS/JUnit INTEGRATION TEST SOURCE -- NOT_RUN in offline environment. */
final class NimbusRs256JwtVerifierIntegrationTest {
  static final Instant NOW = Instant.parse("2026-11-19T07:00:00Z");
  KeyPair access,refresh;
  NimbusRs256JwtVerifier verifier;
  @BeforeEach void keys() throws Exception {
    KeyPairGenerator gen=KeyPairGenerator.getInstance("RSA");gen.initialize(2048);
    access=gen.generateKeyPair();refresh=gen.generateKeyPair();
    var ring=new JwtRsaKeyRing(Map.of("acc-1",(RSAPublicKey)access.getPublic()),
            Map.of("ref-1",(RSAPublicKey)refresh.getPublic()));
    verifier=new NimbusRs256JwtVerifier(ring,"cyberphone-dev","cyberphone-spa");
  }
  String token(KeyPair kp,String kid,String type,String issuer,String audience,
               boolean roleVersion,Instant expiry) throws Exception {
    JWTClaimsSet.Builder b=new JWTClaimsSet.Builder().subject("42")
      .issuer(issuer).audience(audience)
      .jwtID(UUID.randomUUID().toString()).issueTime(Date.from(NOW.minusSeconds(30)))
      .expirationTime(Date.from(expiry))
      .claim("typ",type)
      .claim("sid",UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa").toString());
    if (roleVersion) b.claim("role_version",1);
    else b.claim("generation",2);
    SignedJWT jwt=new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256)
            .type(JOSEObjectType.JWT).keyID(kid).build(),b.build());
    jwt.sign(new RSASSASigner(kp.getPrivate()));
    return jwt.serialize();
  }
  @Test void acceptedAccess() throws Exception {
    var raw=token(access,"acc-1","access","cyberphone-dev","cyberphone-spa",true,NOW.plusSeconds(300));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isPresent());
  }
  @Test void acceptedRefresh() throws Exception {
    var raw=token(refresh,"ref-1","refresh","cyberphone-dev","cyberphone-spa",false,NOW.plusSeconds(3600));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.REFRESH,raw,NOW).isPresent());
  }
  @Test void wrongPurposeNeverCrossesSigningKeys() throws Exception {
    var raw=token(refresh,"ref-1","refresh","cyberphone-dev","cyberphone-spa",false,NOW.plusSeconds(600));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isEmpty());
  }
  @Test void signedWithWrongPrivateKeyIsRejected() throws Exception {
    var raw=token(refresh,"acc-1","access","cyberphone-dev","cyberphone-spa",true,NOW.plusSeconds(300));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isEmpty());
  }
  @Test void tamperedCompactSignatureIsRejected() throws Exception {
    String raw=token(access,"acc-1","access","cyberphone-dev","cyberphone-spa",true,NOW.plusSeconds(300));
    String[] p=raw.split("\\.");
    p[2]=(p[2].charAt(0)=='A'?"B":"A")+p[2].substring(1);
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,String.join(".",p),NOW).isEmpty());
  }
  @Test void unknownKidFailsClosed() throws Exception {
    var raw=token(access,"unknown","access","cyberphone-dev","cyberphone-spa",true,NOW.plusSeconds(300));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isEmpty());
  }
  @Test void expiredRejected() throws Exception {
    var raw=token(access,"acc-1","access","cyberphone-dev","cyberphone-spa",true,NOW.minusSeconds(1));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isEmpty());
  }
  @Test void issuerRejected() throws Exception {
    var raw=token(access,"acc-1","access","attacker","cyberphone-spa",true,NOW.plusSeconds(300));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isEmpty());
  }
  @Test void audienceRejected() throws Exception {
    var raw=token(access,"acc-1","access","cyberphone-dev","attacker",true,NOW.plusSeconds(300));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isEmpty());
  }
  @Test void typeRejected() throws Exception {
    var raw=token(access,"acc-1","refresh","cyberphone-dev","cyberphone-spa",true,NOW.plusSeconds(300));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isEmpty());
  }
  @Test void missingRoleVersionRejected() throws Exception {
    var raw=token(access,"acc-1","access","cyberphone-dev","cyberphone-spa",false,NOW.plusSeconds(300));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isEmpty());
  }
  @Test void accessTtlCeilingRejected() throws Exception {
    var raw=token(access,"acc-1","access","cyberphone-dev","cyberphone-spa",true,NOW.plusSeconds(3600));
    assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,raw,NOW).isEmpty());
  }
}
