package vn.cyberphone.payment;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import vn.cyberphone.payment.service.SePayWebhookSignatureVerifier;
import org.junit.jupiter.api.Test;

class SePayWebhookSignatureVerifierTest {
    private static final String SECRET = "test-webhook-secret-keep-private";

    @Test
    void acceptsValidSignatureForRawBodyAndFreshTimestamp() throws Exception {
        String body = "{\"id\":1001}";
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);

        assertTrue(new SePayWebhookSignatureVerifier(SECRET).verify(body, timestamp, sign(timestamp, body)));
    }

    @Test
    void rejectsTamperedBodyStaleTimestampAndMissingSecret() throws Exception {
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String signature = sign(timestamp, "{\"id\":1001}");
        SePayWebhookSignatureVerifier verifier = new SePayWebhookSignatureVerifier(SECRET);

        assertFalse(verifier.verify("{\"id\":1002}", timestamp, signature));
        assertFalse(verifier.verify("{\"id\":1001}", "1", signature));
        assertFalse(new SePayWebhookSignatureVerifier("").verify("{}", timestamp, signature));
    }

    private static String sign(String timestamp, String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] digest = mac.doFinal((timestamp + "." + body).getBytes(StandardCharsets.UTF_8));
        return "sha256=" + HexFormat.of().formatHex(digest);
    }
}