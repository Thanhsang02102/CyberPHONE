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
            String accountNumber, String accountHolder) {}

    private final RequestAccess access;
    private final String bankName;
    private final String accountNumber;
    private final String accountHolder;
    private final boolean demoMode;

    public PaymentInfoRestController(RequestAccess access,
            @Value("${cyberphone.payment.bank-name:}") String bankName,
            @Value("${cyberphone.payment.account-number:}") String accountNumber,
            @Value("${cyberphone.payment.account-holder:}") String accountHolder,
            @Value("${cyberphone.payment.demo-mode:true}") boolean demoMode) {
        this.access = access;
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.demoMode = demoMode;
    }

    @GetMapping("/api/v1/payments/qr-info")
    public Envelope<QrInfo> info(@RequestHeader(value = "Authorization", required = false) String token) {
        access.self(token);
        boolean configured = accountNumber != null && !accountNumber.isBlank()
                && bankName != null && !bankName.isBlank();
        return new Envelope<>(new QrInfo(configured, demoMode,
                configured ? bankName : null,
                configured ? accountNumber : null,
                configured ? accountHolder : null));
    }
}
