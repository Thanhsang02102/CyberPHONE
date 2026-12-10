package cyberphone.com.warehouse.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import cyberphone.com.security.integration.AccessRequestGate;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService.DeviceRow;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService.InventoryRow;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService.Page;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService.ReceiptRow;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService.Source;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService.SupplierRow;

/**
 * TC-WH-03 (Excel "Kiểm thử"): "Màn kho chỉ đọc fail-closed khi metadata thiếu —
 * GET /warehouse/inventory với tham số trang thiếu. Fail-closed; không để metadata
 * rỗng pass qua."
 *
 * Two distinct situations, asserted separately:
 *  (1) invalid request page/size bounds (missing/zero/oversized) are rejected BEFORE
 *      any source read (require() gate);
 *  (2) source metadata that is missing or empty (null rows, null page object,
 *      page/size mismatch) never passes through to the caller.
 */
class WarehouseInventoryMetadataFailClosedTest {
    private final AccessRequestGate.Principal principal = new AccessRequestGate.Principal(
            1L, UUID.fromString("00000000-0000-0000-0000-000000000001"));

    // Non-final so the mismatch test can override inventory(); default returns honest metadata.
    private static class CountingSource implements Source {
        int reads = 0;
        final Page<SupplierRow> suppliersPage = new Page<>(List.of(new SupplierRow(1, "S", "N", "ACTIVE")), 1, 2, 1);
        final Page<ReceiptRow> receiptsPage = new Page<>(List.of(new ReceiptRow(1, "R", 1, "DRAFT")), 1, 2, 1);
        final Page<DeviceRow> devicesPage = new Page<>(List.of(new DeviceRow(1, 1, "123456789012345", "READY")), 1, 2, 1);
        final Page<InventoryRow> inventoryPage = new Page<>(List.of(new InventoryRow(1, 5, 1, 4, "SKU-1", "Variant 1")), 1, 2, 1);
        @Override public Page<SupplierRow> suppliers(int page, int size) { reads++; return suppliersPage; }
        @Override public Page<ReceiptRow> receipts(int page, int size) { reads++; return receiptsPage; }
        @Override public Page<DeviceRow> devices(int page, int size) { reads++; return devicesPage; }
        @Override public Page<InventoryRow> inventory(int page, int size) { reads++; return inventoryPage; }
    }

    // (1) Request-side: invalid/missing page bounds rejected before any read.
    @Test
    void invalidRequestBoundsRejectedBeforeAnyRead() {
        CountingSource source = new CountingSource();
        var service = new WarehouseReadOnlyCandidateService(p -> {}, source);
        assertThrows(IllegalArgumentException.class, () -> service.inventory(principal, 0, 2));
        assertThrows(IllegalArgumentException.class, () -> service.inventory(principal, -1, 2));
        assertThrows(IllegalArgumentException.class, () -> service.inventory(principal, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> service.inventory(principal, 1, 51));
        assertEquals(0, source.reads, "no repository access for invalid request bounds");
    }

    // (2a) Missing metadata: source returns null page object -> fail closed.
    @Test
    void nullSourcePageRejected() {
        Source source = new Source() {
            @Override public Page<InventoryRow> inventory(int page, int size) { return null; }
            @Override public Page<SupplierRow> suppliers(int page, int size) { return null; }
            @Override public Page<ReceiptRow> receipts(int page, int size) { return null; }
            @Override public Page<DeviceRow> devices(int page, int size) { return null; }
        };
        var service = new WarehouseReadOnlyCandidateService(p -> {}, source);
        assertThrows(NullPointerException.class, () -> service.inventory(principal, 1, 2));
    }

    // (2b) Empty metadata: rows list missing (null) inside the page record -> fail closed.
    @Test
    void nullRowsRejected() {
        assertThrows(NullPointerException.class,
                () -> new Page<>(null, 1, 2, 0));
    }

    // (2c) Labeled-but-wrong metadata (page mismatch) -> fail closed, never passed through.
    @Test
    void metadataMismatchRejected() {
        CountingSource source = new CountingSource() {
            @Override public Page<InventoryRow> inventory(int page, int size) {
                // Source receives the zero-based page (0) and must label its result with the
                // one-based requested page (1). Returning a VALID label (>=1) that differs
                // (2) forces the fail-closed mismatch check in verifiedPage(), not the
                // Page-record bounds check.
                return new Page<>(List.of(new InventoryRow(1, 5, 1, 4, "SKU-1", "Variant 1")), page + 2, size, 1);
            }
        };
        var service = new WarehouseReadOnlyCandidateService(p -> {}, source);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.inventory(principal, 1, 2));
        assertTrue(ex.getMessage().contains("metadata mismatch"));
    }

    // Acceptance path: valid request + honest metadata reaches the caller unchanged.
    @Test
    void validRequestWithHonestMetadataPassesThrough() {
        var service = new WarehouseReadOnlyCandidateService(p -> {}, new CountingSource());
        var page = service.inventory(principal, 1, 2);
        assertEquals(1, page.page());
        assertEquals(2, page.size());
        assertEquals(1, page.rows().size());
    }
}
