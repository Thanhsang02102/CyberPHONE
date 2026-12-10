package cyberphone.com.warehouse.restController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cyberphone.com.account.service.RequestAccess;
import cyberphone.com.security.integration.AccessRequestGate;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class WarehouseReadRestControllerTest {
    private static final String TOKEN = "Bearer header.payload.signature";

    @Test
    void pageTwoDeviceResponseKeepsRowsAndMetadataInsideEnvelope() {
        RequestAccess access = mock(RequestAccess.class);
        WarehouseReadOnlyCandidateService service = mock(WarehouseReadOnlyCandidateService.class);
        AccessRequestGate.Principal principal = new AccessRequestGate.Principal(
                7L, UUID.fromString("00000000-0000-0000-0000-000000000007"));
        var expected = new WarehouseReadOnlyCandidateService.Page<>(
                List.of(new WarehouseReadOnlyCandidateService.DeviceRow(3, 1, "123456789012345", "AVAILABLE")),
                2, 1, 3);
        when(access.requirePrincipal(TOKEN, "ADMIN", "MANAGER", "WAREHOUSE")).thenReturn(principal);
        when(access.requirePermission(TOKEN, "WAREHOUSE_VIEW")).thenReturn(7L);
        when(service.devices(principal, 2, 1)).thenReturn(expected);

        var response = new WarehouseReadRestController(access, service).devices(TOKEN, 2, 1);

        assertSame(expected, response.data());
        assertEquals(2, ((WarehouseReadOnlyCandidateService.Page<?>) response.data()).page());
        verify(access).requirePermission(TOKEN, "WAREHOUSE_VIEW");
        verify(service).devices(principal, 2, 1);
    }

    @Test
    void forbiddenWarehouseReadPropagatesAs403InsteadOfAnEmptyPage() {
        RequestAccess access = mock(RequestAccess.class);
        WarehouseReadOnlyCandidateService service = mock(WarehouseReadOnlyCandidateService.class);
        when(access.requirePrincipal(TOKEN, "ADMIN", "MANAGER", "WAREHOUSE"))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN));

        ResponseStatusException denied = assertThrows(ResponseStatusException.class,
                () -> new WarehouseReadRestController(access, service).devices(TOKEN, 1, 20));

        assertEquals(HttpStatus.FORBIDDEN, denied.getStatusCode());
        verifyNoInteractions(service);
    }
}
