/**
 * Task: S3-08 | Dũng
 */
package vn.cyberphone.payment.restController;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

/** Publishes public bank-transfer instructions without exposing webhook credentials. */
@RestController
@RequestMapping("/api/store")
public class CustomerPaymentInfoRestController {
    private final String bank, bankCode, account, owner, qrImageUrl, paymentCodePrefix;
    private final boolean demoMode, automaticConfirmationAvailable;

    // [S3-08] Khởi tạo lớp và các phụ thuộc cần thiết | Dũng
    public CustomerPaymentInfoRestController(
    @Value("${cyberphone.bank-name:}") String bank,
    @Value("${cyberphone.bank-code:}") String bankCode,
    @Value("${cyberphone.bank-account:}") String account,
    @Value("${cyberphone.bank-owner:}") String owner,
    @Value("${cyberphone.payment-qr-url:}") String qrImageUrl,
    @Value("${cyberphone.sepay-webhook-secret:}") String webhookSecret,
    @Value("${cyberphone.sepay-payment-code-prefix:CP}") String paymentCodePrefix) {
        this.bank = bank.trim();
        this.bankCode = bankCode.trim();
        this.account = account.trim();
        this.owner = owner.trim();
        this.demoMode = account.toUpperCase(java.util.Locale.ROOT).contains("DEMO")
        || bank.toUpperCase(java.util.Locale.ROOT).contains("DEMO")
        || owner.toUpperCase(java.util.Locale.ROOT).contains("DEMO");
        // Only local same-origin assets or HTTPS URLs. Prevent javascript/data: URL injection.
        this.qrImageUrl = qrImageUrl.startsWith("/") && !qrImageUrl.startsWith("//")
        || qrImageUrl.startsWith("https://") ? qrImageUrl : "";
        String normalizedPrefix = paymentCodePrefix.trim().toUpperCase(java.util.Locale.ROOT);
        this.paymentCodePrefix = normalizedPrefix.matches("[A-Z0-9]{2,20}") ? normalizedPrefix : "CP";
        this.automaticConfirmationAvailable = !demoMode && !bank.isBlank() && !bankCode.isBlank() && !account.isBlank()
                && !owner.isBlank() && !webhookSecret.isBlank();
    }

    @GetMapping("/payment-instructions")

    // [S3-08] Hiển thị hướng dẫn chuyển khoản và QR ở Checkout; API GET /payment-instructions | Dũng
    public Map<String, Object> info() {
        return Map.of("bankName", bank, "bankCode", bankCode, "accountNumber", account,
        "accountHolder", owner,"qrImageUrl", qrImageUrl,
        "paymentCodePrefix", paymentCodePrefix,
        "configured", !bank.isBlank() && !account.isBlank() && !owner.isBlank()
                && (!qrImageUrl.isBlank() || !bankCode.isBlank()),
        "automaticConfirmationAvailable", automaticConfirmationAvailable,
        "manualConfirmationRequired", !automaticConfirmationAvailable,"demoMode", demoMode);
    }
}
