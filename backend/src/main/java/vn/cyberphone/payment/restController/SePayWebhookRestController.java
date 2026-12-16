package vn.cyberphone.payment.restController;

import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.cyberphone.payment.dto.SePayWebhookPayload;
import vn.cyberphone.payment.service.SePayWebhookService;
import vn.cyberphone.payment.service.SePayWebhookSignatureVerifier;

@RestController
@RequestMapping("/api/webhooks/sepay")
public class SePayWebhookRestController {
    private static final int MAX_BODY_LENGTH = 65_536;
    private final ObjectMapper objectMapper;
    private final SePayWebhookService service;
    private final SePayWebhookSignatureVerifier signatureVerifier;

    public SePayWebhookRestController(ObjectMapper objectMapper, SePayWebhookService service,
            SePayWebhookSignatureVerifier signatureVerifier) {
        this.objectMapper = objectMapper;
        this.service = service;
        this.signatureVerifier = signatureVerifier;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Boolean>> receive(
            @RequestBody String rawBody,
            @RequestHeader(value = "X-SePay-Timestamp", required = false) String timestamp,
            @RequestHeader(value = "X-SePay-Signature", required = false) String signature) {
        if (!signatureVerifier.isConfigured()) {
            return response(HttpStatus.SERVICE_UNAVAILABLE, false);
        }
        if (rawBody == null || rawBody.isBlank() || rawBody.length() > MAX_BODY_LENGTH) {
            return response(HttpStatus.BAD_REQUEST, false);
        }
        if (!signatureVerifier.verify(rawBody, timestamp, signature)) {
            return response(HttpStatus.UNAUTHORIZED, false);
        }

        final SePayWebhookPayload payload;
        try {
            payload = objectMapper.readValue(rawBody, SePayWebhookPayload.class);
        } catch (JsonProcessingException exception) {
            return response(HttpStatus.BAD_REQUEST, false);
        }
        if (payload.id() == null || payload.id() <= 0 || payload.transferAmount() == null
                || payload.transferAmount().signum() <= 0 || payload.transferType() == null
                || payload.accountNumber() == null || payload.accountNumber().isBlank()
                || payload.content() == null || payload.content().length() > 500
                || payload.gateway() != null && payload.gateway().length() > 80
                || payload.accountNumber().length() > 80
                || payload.code() != null && payload.code().length() > 100
                || payload.referenceCode() != null && payload.referenceCode().length() > 120) {
            return response(HttpStatus.BAD_REQUEST, false);
        }

        try {
            service.process(payload, rawBody);
        } catch (DataIntegrityViolationException exception) {
            if (service.alreadyReceived(payload.id())) return response(HttpStatus.OK, true);
            throw exception;
        }
        return response(HttpStatus.OK, true);
    }

    private static ResponseEntity<Map<String, Boolean>> response(HttpStatus status, boolean success) {
        return ResponseEntity.status(status).body(Map.of("success", success));
    }
}