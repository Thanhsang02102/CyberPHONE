package cyberphone.com.warehouse.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import cyberphone.com.security.integration.AccessRequestGate;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService.*;

/** JUnit source; actual engine execution REQUIRES Maven/JUnit (not present offline). */
class WarehousePageMetadataFailClosedTest {
    private final AccessRequestGate.Principal principal = new AccessRequestGate.Principal(
            1L, UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final class FakeSource implements Source {
        final AtomicInteger reads = new AtomicInteger();
        int responsePage = 1, responseSize = 2;
        @Override public Page<SupplierRow> suppliers(int page,int size) {
            reads.incrementAndGet();return new Page<>(List.of(new SupplierRow(1,"S","N","ACTIVE")),
                    responsePage,responseSize,10);
        }
        @Override public Page<ReceiptRow> receipts(int page,int size) {
            reads.incrementAndGet();return new Page<>(List.of(new ReceiptRow(1,"R",1,"DRAFT")),
                    responsePage,responseSize,10);
        }
        @Override public Page<DeviceRow> devices(int page,int size) {
            reads.incrementAndGet();return new Page<>(List.of(new DeviceRow(1,1,"123456789012345","READY")),
                    responsePage,responseSize,10);
        }
        @Override public Page<InventoryRow> inventory(int page,int size) {
            reads.incrementAndGet();return new Page<>(List.of(new InventoryRow(1,2,1,1,"SKU-1","Variant 1")),
                    responsePage,responseSize,10);
        }
    }
    @Test void pageMismatchRejectedAcrossAllReads() {
        var source = new FakeSource();source.responsePage=2;
        var service = new WarehouseReadOnlyCandidateService(p->{},source);
        assertThrows(IllegalStateException.class,()->service.suppliers(principal,1,2));
        assertThrows(IllegalStateException.class,()->service.receipts(principal,1,2));
        assertThrows(IllegalStateException.class,()->service.devices(principal,1,2));
        assertThrows(IllegalStateException.class,()->service.inventory(principal,1,2));
        assertEquals(4,source.reads.get());
    }
    @Test void sizeMismatchRejectedAcrossAllReads() {
        var source = new FakeSource();source.responseSize=1;
        var service = new WarehouseReadOnlyCandidateService(p->{},source);
        assertThrows(IllegalStateException.class,()->service.suppliers(principal,1,2));
        assertThrows(IllegalStateException.class,()->service.receipts(principal,1,2));
        assertThrows(IllegalStateException.class,()->service.devices(principal,1,2));
        assertThrows(IllegalStateException.class,()->service.inventory(principal,1,2));
    }
    @Test void denyRbacBeforeRepositoryAccess() {
        var source = new FakeSource();
        var service = new WarehouseReadOnlyCandidateService(p->{throw new SecurityException("denied");},source);
        assertThrows(SecurityException.class,()->service.suppliers(principal,1,2));
        assertEquals(0,source.reads.get());
    }
    @Test void acceptedPageRetainsShape() {
        var source = new FakeSource();
        var service = new WarehouseReadOnlyCandidateService(p->{},source);
        var page = service.inventory(principal,1,2);
        assertEquals(1,page.page());assertEquals(2,page.size());
        assertEquals(1,page.rows().size());assertEquals(10L,page.total());
    }
}
