package vn.cyberphone.payment.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Verifies SePay's HMAC-SHA256 signature against the unmodified request body. */
@Component
public class SePayWebhookSignatureVerifier {
    private final String secret;

    public SePayWebhookSignatureVerifier(
            @Value("${cyberphone.sepay-webhook-secret:}") String secret) {
        this.secret = secret == null ? "" : secret.trim();
    }

    public boolean isConfigured() {
        return !secret.isBlank();
    }

    public boolean verify(String rawBody, String timestampHeader, String signatureHeader) {
        if (!isConfigured() || rawBody == null || timestampHeader == null || signatureHeader == null) {
            return false;
        }

        final long timestamp;
        try {
            timestamp = Long.parseLong(timestampHeader);
        } catch (NumberFormatException exception) {
            return false;
        }

        long now = System.currentTimeMillis() / 1000;
        if (timestamp <= 0 || timestamp < now - 300 || timestamp > now + 300) {
            return false;
        }

        String signature = signatureHeader.trim().toLowerCase(Locale.ROOT);
        if (!signature.matches("sha256=[0-9a-f]{64}")) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal((timestampHeader + "." + rawBody).getBytes(StandardCharsets.UTF_8));
            String expected = "sha256=" + HexFormat.of().formatHex(digest);
            return MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII),
                    signature.getBytes(StandardCharsets.US_ASCII));
        } catch (java.security.GeneralSecurityException exception) {
            throw new IllegalStateException("HMAC-SHA256 is unavailable", exception);
        }
    }
}