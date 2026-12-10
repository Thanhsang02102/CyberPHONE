package cyberphone.com.ops;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Future real JUnit 5 test. NOT_RUN in offline JDK-only environment. */
class BackendEnvironmentPreflightTest {
    @TempDir Path temp;

    private Path publicPem(String name) throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA"); gen.initialize(2048);
        KeyPair keys = gen.generateKeyPair();
        Path target = temp.resolve(name + ".pem");
        Files.writeString(target, "-----BEGIN PUBLIC KEY-----\n"
                + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(keys.getPublic().getEncoded())
                + "\n-----END PUBLIC KEY-----\n");
        return target;
    }
    private Map<String,String> good() throws Exception {
        Map<String,String> vars = new HashMap<>();
        vars.put("CYBERPHONE_V36_DB_URL", "jdbc:sqlserver://localhost:1433;databaseName=Cyberphone_DATN_CODE0083_TEST;encrypt=true;trustServerCertificate=false");
        vars.put("CYBERPHONE_V36_DB_NAME_EXPECTED", "Cyberphone_DATN_CODE0083_TEST");
        vars.put("CYBERPHONE_V36_DB_USER", "fixture");
        vars.put("CYBERPHONE_V36_DB_PASSWORD", "test-secret-never-log");
        vars.put("CYBERPHONE_V36_JWT_ISSUER", "test-issuer");
        vars.put("CYBERPHONE_V36_JWT_AUDIENCE", "test-audience");
        vars.put("CYBERPHONE_V36_ACCESS_KID", "access-key");
        vars.put("CYBERPHONE_V36_REFRESH_KID", "refresh-key");
        vars.put("CYBERPHONE_V36_ACCESS_PUBKEY_ABSOLUTE_PATH", publicPem("access").toString());
        vars.put("CYBERPHONE_V36_REFRESH_PUBKEY_ABSOLUTE_PATH", publicPem("refresh").toString());
        return vars;
    }
    @Test void secureCode0083TestConfigAcceptedWithoutNetwork() throws Exception {
        assertTrue(BackendEnvironmentPreflight.inspect(good()).isEmpty());
    }
    @Test void v15DatabaseRejected() throws Exception {
        var env = good(); env.put("CYBERPHONE_V36_DB_URL", env.get("CYBERPHONE_V36_DB_URL").replace("Cyberphone_DATN_CODE0083_TEST", "CyberPhone_V15"));
        assertTrue(BackendEnvironmentPreflight.inspect(env).stream().anyMatch(i -> i.code().equals("DATABASE_NAME_MISMATCH")));
    }
    @Test void legacyV36DatabaseNameRejected() throws Exception {
        var env = good();
        env.put("CYBERPHONE_V36_DB_URL", env.get("CYBERPHONE_V36_DB_URL").replace("Cyberphone_DATN_TEST", "CyberPhone_V36_TEST"));
        env.put("CYBERPHONE_V36_DB_NAME_EXPECTED", "CyberPhone_V36_TEST");
        assertTrue(BackendEnvironmentPreflight.inspect(env).stream().anyMatch(i -> i.code().equals("UNSAFE_EXPECTED_DATABASE")));
    }
    @Test void code0083DevNameAccepted() throws Exception {
        var env = good();
        env.put("CYBERPHONE_V36_DB_URL", env.get("CYBERPHONE_V36_DB_URL").replace("Cyberphone_DATN_CODE0083_TEST", "Cyberphone_DATN_CODE0083"));
        env.put("CYBERPHONE_V36_DB_NAME_EXPECTED", "Cyberphone_DATN_CODE0083");
        assertTrue(BackendEnvironmentPreflight.inspect(env).isEmpty());
    }
    @Test void legacyDatnDatabaseRejected() throws Exception {
        var env = good();
        env.put("CYBERPHONE_V36_DB_URL", env.get("CYBERPHONE_V36_DB_URL").replace("Cyberphone_DATN_CODE0083_TEST", "Cyberphone_DATN"));
        env.put("CYBERPHONE_V36_DB_NAME_EXPECTED", "Cyberphone_DATN");
        assertTrue(BackendEnvironmentPreflight.inspect(env).stream().anyMatch(i -> i.code().equals("UNSAFE_EXPECTED_DATABASE")));
    }
    @Test void loopbackDevTlsConvenienceAccepted() throws Exception {
        var env = good(); env.put("CYBERPHONE_V36_DB_URL", env.get("CYBERPHONE_V36_DB_URL").replace("trustServerCertificate=false", "trustServerCertificate=true"));
        assertTrue(BackendEnvironmentPreflight.inspect(env).isEmpty());
    }
    @Test void remoteCertificateBypassRejected() throws Exception {
        var env = good(); env.put("CYBERPHONE_V36_DB_URL", env.get("CYBERPHONE_V36_DB_URL")
                .replace("localhost", "db.example.com").replace("trustServerCertificate=false", "trustServerCertificate=true"));
        assertTrue(BackendEnvironmentPreflight.inspect(env).stream().anyMatch(i -> i.code().equals("TLS_CERT_VALIDATION_REQUIRED")));
    }
    @Test void loopbackUrlOverrideRejected() throws Exception {
        var env = good(); env.put("CYBERPHONE_V36_DB_URL", env.get("CYBERPHONE_V36_DB_URL")
                .replace("trustServerCertificate=false", "trustServerCertificate=true;serverName=db.example.com"));
        assertTrue(BackendEnvironmentPreflight.inspect(env).stream().anyMatch(i -> i.code().equals("TLS_CERT_VALIDATION_REQUIRED")));
    }
    @Test void unencryptedTransportRejected() throws Exception {
        var env = good(); env.put("CYBERPHONE_V36_DB_URL", env.get("CYBERPHONE_V36_DB_URL").replace("encrypt=true", "encrypt=false"));
        assertTrue(BackendEnvironmentPreflight.inspect(env).stream().anyMatch(i -> i.code().equals("TLS_ENCRYPTION_REQUIRED")));
    }
    @Test void reusedSigningKeyRejected() throws Exception {
        var env = good(); env.put("CYBERPHONE_V36_REFRESH_PUBKEY_ABSOLUTE_PATH", env.get("CYBERPHONE_V36_ACCESS_PUBKEY_ABSOLUTE_PATH"));
        assertTrue(BackendEnvironmentPreflight.inspect(env).stream().anyMatch(i -> i.code().equals("SAME_RSA_KEY")));
    }
}
