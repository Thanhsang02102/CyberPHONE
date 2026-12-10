package cyberphone.com.warehouse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.warehouse.dto.InventoryCatalogEvidence;
import cyberphone.com.warehouse.service.InventoryCatalogDriftReviewPolicy;

/** CODE0044 source-only candidate. JUnit runtime pending owner verification. */
public class InventoryCatalogDriftPolicyTest {
    private static InventoryCatalogEvidence evidence(String sku) {
        return new InventoryCatalogEvidence(3,5,"IPHONE","ACTIVE","ACTIVE",sku,
            new BigDecimal("1000.00"),null,LocalDateTime.of(2026,11,20,10,0),
            LocalDateTime.of(2026,11,20,10,0));
    }
    @Test void unchangedEvidenceNeverAuthorizesWrite() {
        var a=InventoryCatalogDriftReviewPolicy.compare(evidence("A"),evidence("A"));
        assertFalse(a.driftObserved());
        assertFalse(a.authorizedForWarehouseWrite());
    }
    @Test void changedSkuIsDetectedWithoutApproval() {
        var a=InventoryCatalogDriftReviewPolicy.compare(evidence("A"),evidence("B"));
        assertTrue(a.driftObserved());
        assertFalse(a.authorizedForWarehouseWrite());
        assertEquals(1,a.changedFields().size());
    }
    @Test void mismatchedVariantFailsClosed() {
        assertThrows(IllegalArgumentException.class,()->InventoryCatalogDriftReviewPolicy.compare(evidence("A"),
            new InventoryCatalogEvidence(4,5,"IPHONE","ACTIVE","ACTIVE","A",BigDecimal.ONE,null,
            LocalDateTime.of(2026,11,20,10,0),LocalDateTime.of(2026,11,20,10,0))));
    }
}
