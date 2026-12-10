package cyberphone.com.order.restController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cyberphone.com.account.service.RequestAccess;
import cyberphone.com.order.service.CheckoutProgrammaticTransactionSupervisor;
import cyberphone.com.security.integration.AccessRequestGate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class CheckoutSubmitRestControllerTest {
    @Test
    void checkoutRequiresOrderCreateAndThenRespectsDisabledWriteGate() {
        RequestAccess access = mock(RequestAccess.class);
        when(access.requirePermissionPrincipal("Bearer token", "ORDER_CREATE"))
                .thenReturn(new AccessRequestGate.Principal(42L,
                        UUID.fromString("11111111-2222-4333-8444-555555555555")));
        CheckoutSubmitRestController controller = new CheckoutSubmitRestController(
                access, mock(CheckoutProgrammaticTransactionSupervisor.class), false);

        ResponseStatusException disabled = assertThrows(ResponseStatusException.class,
                () -> controller.submit("Bearer token", "application/json", "{}".getBytes()));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, disabled.getStatusCode());
        verify(access).requirePermissionPrincipal("Bearer token", "ORDER_CREATE");
    }

    @Test
    void checkoutDoesNotProceedWhenPermissionIsDenied() {
        RequestAccess access = mock(RequestAccess.class);
        when(access.requirePermissionPrincipal("Bearer token", "ORDER_CREATE"))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN));
        CheckoutSubmitRestController controller = new CheckoutSubmitRestController(
                access, mock(CheckoutProgrammaticTransactionSupervisor.class), true);

        ResponseStatusException denied = assertThrows(ResponseStatusException.class,
                () -> controller.submit("Bearer token", "application/json", "{}".getBytes()));

        assertEquals(HttpStatus.FORBIDDEN, denied.getStatusCode());
        verify(access).requirePermissionPrincipal("Bearer token", "ORDER_CREATE");
    }
}
