package cyberphone.com.warehouse;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import cyberphone.com.warehouse.dto.InventoryCatalogEvidence;
import cyberphone.com.warehouse.service.InventoryCatalogReadSequenceReviewPolicy;
import cyberphone.com.warehouse.service.InventoryCatalogReadSequenceReviewPolicy.*;
import cyberphone.com.warehouse.service.InventoryCatalogFreshnessReviewPolicy.ReadSource;
import cyberphone.com.warehouse.service.InventoryCatalogFreshnessReviewPolicy.ReadEvidence;
import cyberphone.com.warehouse.service.InventoryCatalogObservationSeriesPolicy.Observation;

/** Compile-only candidate; execute in real JUnit/Spring environment after Sprint 6. */
class InventoryCatalogReadSequenceReviewPolicyTest {
    private static final LocalDateTime t=LocalDateTime.of(2026,11,20,16,0);
    private static final Instant instant=Instant.parse("2026-11-20T09:00:00Z");
    static Point point(int i, String sku) {
        return new Point("tx-a",new Observation(t.plusSeconds(i),
                new InventoryCatalogEvidence(11,22,"IPHONE","ACTIVE","ACTIVE",sku,
                        BigDecimal.TEN,null,t,t)),
                new ReadEvidence(ReadSource.FIRST_LEVEL_CACHE,instant.plusSeconds(i),true,false,false,false));
    }
    @Test void observedAbaAndCacheCannotAuthorize() {
        var r=InventoryCatalogReadSequenceReviewPolicy.review(List.of(
                point(0,"A"),point(1,"B"),point(2,"A")));
        assertTrue(r.has(Concern.OBSERVED_ABA));
        assertTrue(r.has(Concern.DECLARED_CACHED_READ));
        assertFalse(r.warehouseWriteAuthorized());
    }
    @Test void repeatedEvidenceNeverAuthorizes() {
        var r=InventoryCatalogReadSequenceReviewPolicy.review(List.of(point(0,"A"),point(1,"A")));
        assertFalse(r.warehouseWriteAuthorized());
        assertTrue(r.has(Concern.RUNTIME_SQL_EVIDENCE_NOT_VERIFIED));
    }
    @Test void nonMonotonicReadEvidenceRejected() {
        assertThrows(IllegalArgumentException.class,()->InventoryCatalogReadSequenceReviewPolicy.review(
                List.of(point(0,"A"),point(0,"B"))));
    }
}
