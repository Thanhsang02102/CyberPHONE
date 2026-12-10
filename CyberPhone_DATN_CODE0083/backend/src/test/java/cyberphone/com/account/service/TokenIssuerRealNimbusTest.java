package cyberphone.com.account.service;

import cyberphone.com.security.crypto.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Runs with REAL Nimbus + JCA under Maven; offline stub compiler is not proof of this test's runtime. */
class TokenIssuerRealNimbusTest {
    @Test void accessRefreshUseDistinctTrustedKeysAndClaims() throws Exception {
        KeyPairGenerator generator=KeyPairGenerator.getInstance("RSA");generator.initialize(2048);
        KeyPair a=generator.generateKeyPair(), r=generator.generateKeyPair();
        Path pa=Files.createTempFile("access-key", ".pem");
        Path pr=Files.createTempFile("refresh-key", ".pem");
        try {
            Files.writeString(pa,pem(a),StandardCharsets.US_ASCII);
            Files.writeString(pr,pem(r),StandardCharsets.US_ASCII);
            JwtRsaKeyRing keys=new JwtRsaKeyRing(Map.of("access",(RSAPublicKey)a.getPublic()),
                Map.of("refresh",(RSAPublicKey)r.getPublic()));
            TokenIssuer signer=new TokenIssuer("local-issuer","api","access","refresh",
                pa.toString(),pr.toString(),keys);
            UUID sid=UUID.randomUUID();Instant now=Instant.now();
            String access=signer.sign(42,sid,3,0,now,now.plusSeconds(600),false);
            String refresh=signer.sign(42,sid,3,1,now,now.plusSeconds(3600),true);
            NimbusRs256JwtVerifier verifier=new NimbusRs256JwtVerifier(keys,"local-issuer","api");
            assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,access,now.plusSeconds(2)).isPresent());
            assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.REFRESH,refresh,now.plusSeconds(2)).isPresent());
            assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.REFRESH,access,now.plusSeconds(2)).isEmpty());
            assertTrue(verifier.verify(JwtRegisteredClaimsPolicy.Kind.ACCESS,refresh,now.plusSeconds(2)).isEmpty());
            JwtRegisteredClaimsPolicy.ParsedClaims claims=verifier.verify(
                 JwtRegisteredClaimsPolicy.Kind.ACCESS,access,now.plusSeconds(2)).orElseThrow();
            assertEquals(42L,claims.sub().longValue());assertEquals(sid,claims.sid());assertEquals(3L,claims.roleVersion().longValue());
        } finally {Files.deleteIfExists(pa);Files.deleteIfExists(pr);}
    }
    @Test void signingPrivateKeyMustMatchConfiguredPublicKey() throws Exception {
        KeyPairGenerator generator=KeyPairGenerator.getInstance("RSA");generator.initialize(2048);
        KeyPair a=generator.generateKeyPair(),different=generator.generateKeyPair();
        Path pa=Files.createTempFile("access-key", ".pem");Path pr=Files.createTempFile("refresh-key", ".pem");
        try{
            Files.writeString(pa,pem(a));Files.writeString(pr,pem(different));
            JwtRsaKeyRing ring=new JwtRsaKeyRing(Map.of("access",(RSAPublicKey)different.getPublic()),
                Map.of("refresh",(RSAPublicKey)a.getPublic()));
            assertThrows(IllegalStateException.class,()->new TokenIssuer("local-issuer","api","access","refresh",
                pa.toString(),pr.toString(),ring));
        } finally{Files.deleteIfExists(pa);Files.deleteIfExists(pr);}
    }
    private static String pem(KeyPair pair){return "-----BEGIN PRIVATE KEY-----\n"+
        Base64.getMimeEncoder(64,new byte[]{'\n'}).encodeToString(pair.getPrivate().getEncoded())+
        "\n-----END PRIVATE KEY-----\n";}
}
