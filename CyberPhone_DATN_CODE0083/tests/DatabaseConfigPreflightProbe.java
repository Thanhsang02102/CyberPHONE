import cyberphone.com.ops.BackendEnvironmentPreflight;
import java.nio.file.*;
import java.security.*;
import java.util.*;

/** JDK-only inspection of backend config. No JDBC or Spring Boot invoked. */
public final class DatabaseConfigPreflightProbe {
    private static int count = 0;
    private static void ok(boolean pass, String description) {
        if (!pass) throw new AssertionError(description);
        System.out.println("PASS " + (++count) + " | " + description);
    }
    private static Path pub(Path path) throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA"); generator.initialize(2048);
        var key = generator.generateKeyPair().getPublic();
        Files.writeString(path, "-----BEGIN PUBLIC KEY-----\n"
                + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(key.getEncoded())
                + "\n-----END PUBLIC KEY-----\n");
        return path;
    }
    private static boolean has(Map<String,String> v, String issue) {
        return BackendEnvironmentPreflight.inspect(v).stream().anyMatch(i->i.code().equals(issue));
    }
    public static void main(String[] args) throws Exception {
        Path d = Files.createTempDirectory("datn-preflight-");
        Path a = d.resolve("access-public.pem"), b=d.resolve("refresh-public.pem");
        try {
            pub(a);pub(b);
            Map<String,String> good=new HashMap<>();
            good.put("CYBERPHONE_V36_DB_URL","jdbc:sqlserver://localhost:1433;databaseName=Cyberphone_DATN_CODE0083;encrypt=true;trustServerCertificate=false");
            good.put("CYBERPHONE_V36_DB_NAME_EXPECTED","Cyberphone_DATN_CODE0083");
            good.put("CYBERPHONE_V36_DB_USER","dbfixture");
            good.put("CYBERPHONE_V36_DB_PASSWORD","do-not-log");
            good.put("CYBERPHONE_V36_JWT_ISSUER","fixture");
            good.put("CYBERPHONE_V36_JWT_AUDIENCE","fixture");
            good.put("CYBERPHONE_V36_ACCESS_KID","local-access");
            good.put("CYBERPHONE_V36_REFRESH_KID","local-refresh");
            good.put("CYBERPHONE_V36_ACCESS_PUBKEY_ABSOLUTE_PATH",a.toString());
            good.put("CYBERPHONE_V36_REFRESH_PUBKEY_ABSOLUTE_PATH",b.toString());
            ok(BackendEnvironmentPreflight.inspect(good).isEmpty(),"DEV CODE0083 valid");
            Map<String,String> t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_DB_URL",t.get("CYBERPHONE_V36_DB_URL").replace("Cyberphone_DATN_CODE0083","Cyberphone_DATN_CODE0083_TEST"));
            t.put("CYBERPHONE_V36_DB_NAME_EXPECTED","Cyberphone_DATN_CODE0083_TEST");
            ok(BackendEnvironmentPreflight.inspect(t).isEmpty(),"TEST CODE0083 valid");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_DB_URL",t.get("CYBERPHONE_V36_DB_URL").replace("Cyberphone_DATN_CODE0083","CyberPhone_V36_DEV"));
            t.put("CYBERPHONE_V36_DB_NAME_EXPECTED","CyberPhone_V36_DEV");
            ok(has(t,"UNSAFE_EXPECTED_DATABASE"),"Legacy V36 name denied");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_DB_URL",t.get("CYBERPHONE_V36_DB_URL").replace("Cyberphone_DATN_CODE0083","Cyberphone_DATN"));
            t.put("CYBERPHONE_V36_DB_NAME_EXPECTED","Cyberphone_DATN");
            ok(has(t,"UNSAFE_EXPECTED_DATABASE"),"Legacy DATN name denied");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_DB_URL",t.get("CYBERPHONE_V36_DB_URL").replace("Cyberphone_DATN_CODE0083","Cyberphone_DATN_CODE0083_TEST"));
            ok(has(t,"DATABASE_NAME_MISMATCH"),"URL mismatch denied");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_DB_NAME_EXPECTED","Cyberphone_DATN_PROD");
            ok(has(t,"UNSAFE_EXPECTED_DATABASE"),"Unsafe PROD name denied");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_DB_URL",t.get("CYBERPHONE_V36_DB_URL").replace("trustServerCertificate=false","trustServerCertificate=true"));
            ok(BackendEnvironmentPreflight.inspect(t).isEmpty(),"Loopback self-signed TLS DEV permitted");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_DB_URL",t.get("CYBERPHONE_V36_DB_URL").replace("localhost","sql.remote.invalid").replace("trustServerCertificate=false","trustServerCertificate=true"));
            ok(has(t,"TLS_CERT_VALIDATION_REQUIRED"),"Remote SQL certificate bypass denied");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_DB_URL",t.get("CYBERPHONE_V36_DB_URL").replace("trustServerCertificate=false","trustServerCertificate=true;serverName=sql.remote.invalid"));
            ok(has(t,"TLS_CERT_VALIDATION_REQUIRED"),"Loopback override rejected");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_DB_URL",t.get("CYBERPHONE_V36_DB_URL").replace("encrypt=true","encrypt=false"));
            ok(has(t,"TLS_ENCRYPTION_REQUIRED"),"Unencrypted SQL rejected");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_REFRESH_PUBKEY_ABSOLUTE_PATH",a.toString());
            ok(has(t,"SAME_RSA_KEY"),"Access/refresh key reuse denied");
            t=new HashMap<>(good);
            t.put("CYBERPHONE_V36_ACCESS_KID","wrong key");
            ok(has(t,"INVALID_ACCESS_KID"),"Malformed KID denied");
            System.out.println("TOTAL " + count + "/" + count + " PASS (JDK-only, no DB runtime)");
        } finally {
            Files.deleteIfExists(a);Files.deleteIfExists(b);Files.deleteIfExists(d);
        }
    }
}
