package cyberphone.com.payment.restController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import cyberphone.com.account.service.RequestAccess;
import org.junit.jupiter.api.Test;

class PaymentInfoRestControllerTest {
    @Test
    void configuredQrReturnsOnlySafeImageLocationAlongsideDisplayDetails() {
        var access = mock(RequestAccess.class);
        var controller = new PaymentInfoRestController(access, "DEMO BANK", "0000000000",
                "DEMO OWNER", "/payment-qr-demo.svg", true);

        var result = controller.info("Bearer test").data();

        assertTrue(result.configured());
        assertTrue(result.demoMode());
        assertEquals("/payment-qr-demo.svg", result.qrImageUrl());
        assertEquals("0000000000", result.accountNumber());
        verify(access).self("Bearer test");
    }

    @Test
    void unsafeOrMissingQrLocationKeepsQrUnconfigured() {
        var access = mock(RequestAccess.class);
        var controller = new PaymentInfoRestController(access, "DEMO BANK", "0000000000",
                "DEMO OWNER", "javascript:alert(1)", true);

        var result = controller.info(null).data();

        assertFalse(result.configured());
        assertEquals(null, result.qrImageUrl());
        assertEquals(null, result.accountNumber());
    }
}
