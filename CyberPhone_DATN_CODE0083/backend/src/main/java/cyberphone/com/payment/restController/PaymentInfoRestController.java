package cyberphone.com.payment.restController;

import cyberphone.com.account.service.RequestAccess;
import cyberphone.com.common.dto.Envelope;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

/**
 * Read-only presentation info for the QR/bank-transfer block on checkout.
 * Exposes only demo display values from config; never banking credentials or keys.
 */
@RestController
public class PaymentInfoRestController {
    public record QrInfo(boolean configured, boolean demoMode, String bankName,
            String accountNumber, String accountHolder, String qrImageUrl) {}

    private final RequestAccess access;
    private final String bankName;
    private final String accountNumber;
    private final String accountHolder;
    private final String qrImageUrl;
    private final boolean demoMode;

    public PaymentInfoRestController(RequestAccess access,
            @Value("${cyberphone.payment.bank-name:}") String bankName,
            @Value("${cyberphone.payment.account-number:}") String accountNumber,
            @Value("${cyberphone.payment.account-holder:}") String accountHolder,
            @Value("${cyberphone.payment.qr-image-url:}") String qrImageUrl,
            @Value("${cyberphone.payment.demo-mode:true}") boolean demoMode) {
        this.access = access;
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.qrImageUrl = qrImageUrl;
        this.demoMode = demoMode;
    }

    @GetMapping("/api/v1/payments/qr-info")
    public Envelope<QrInfo> info(@RequestHeader(value = "Authorization", required = false) String token) {
        access.self(token);
        boolean configured = accountNumber != null && !accountNumber.isBlank()
                && bankName != null && !bankName.isBlank() && safeQrUrl(qrImageUrl);
        return new Envelope<>(new QrInfo(configured, demoMode,
                configured ? bankName : null,
                configured ? accountNumber : null,
                configured ? accountHolder : null,
                configured ? qrImageUrl : null));
    }

    private static boolean safeQrUrl(String value) {
        if (value == null || value.isBlank() || value.chars().anyMatch(Character::isISOControl)) return false;
        String candidate = value.strip();
        if (candidate.startsWith("/"))
            return !candidate.startsWith("//") && !candidate.contains("\\")
                    && java.util.Arrays.stream(candidate.split("/"))
                            .noneMatch(segment -> "..".equals(segment));
        try {
            java.net.URI uri = java.net.URI.create(candidate);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null;
        } catch (IllegalArgumentException invalid) {
            return false;
        }
    }
}
