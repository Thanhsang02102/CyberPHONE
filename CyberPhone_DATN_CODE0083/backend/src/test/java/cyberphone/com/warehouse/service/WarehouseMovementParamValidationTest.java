package cyberphone.com.warehouse.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import cyberphone.com.warehouse.repository.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * SUPPLEMENTARY pagination-parameter test for GET /warehouse/inventory/movements.
 * NOT TC-WH-03 (that is the inventory metadata fail-closed case, see
 * WarehouseInventoryMetadataFailClosedTest). Verifies that invalid pagination
 * parameters are rejected with HTTP 400 before any repository access, and that a
 * valid request maps to the correct zero-based PageRequest.
 */
class WarehouseMovementParamValidationTest {

    private WarehouseDetailReadService service(InventoryMovementRepository movements) {
        return new WarehouseDetailReadService(mock(DeviceUnitRepository.class), movements,
                mock(StockReceiptRepository.class), mock(StockReceiptItemRepository.class),
                mock(StockReceiptDeviceRepository.class));
    }

    @Test
    void invalidPageRejectedBeforeRepository() {
        InventoryMovementRepository movements = mock(InventoryMovementRepository.class);
        WarehouseDetailReadService svc = service(movements);
        for (int[] bad : new int[][]{{0, 20}, {-1, 20}, {1, 0}, {1, 51}}) {
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> svc.movementPage(bad[0], bad[1], null));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        }
        verifyNoInteractions(movements);
    }

    @Test
    void validPageRequestsZeroBasedPageAndReflectsMetadata() {
        InventoryMovementRepository movements = mock(InventoryMovementRepository.class);
        when(movements.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 10), 0));
        WarehouseDetailReadService svc = service(movements);
        var result = svc.movementPage(2, 10, null); // request page 2 -> zero-based index 1
        verify(movements).findAll(PageRequest.of(1, 10, org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.DESC, "id")));
        assertEquals(1, result.getNumber());
        assertEquals(10, result.getSize());
    }
}
