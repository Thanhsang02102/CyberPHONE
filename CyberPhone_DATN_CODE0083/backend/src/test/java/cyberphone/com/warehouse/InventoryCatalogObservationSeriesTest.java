package cyberphone.com.warehouse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.warehouse.dto.InventoryCatalogEvidence;
import cyberphone.com.warehouse.service.InventoryCatalogObservationSeriesPolicy;
import cyberphone.com.warehouse.service.InventoryCatalogObservationSeriesPolicy.Observation;

/** CODE0045 test SOURCE: JUnit runtime pending on owner's Maven environment. */
class InventoryCatalogObservationSeriesTest {
    private static LocalDateTime now = LocalDateTime.of(2026, 11, 20, 15, 0);
    private static InventoryCatalogEvidence e(String sku) {
        return new InventoryCatalogEvidence(5, 6, "IPHONE", "ACTIVE", "ACTIVE", sku,
                BigDecimal.TEN, null, now, now);
    }
    @Test void observedAbaIsDetectedButCannotAuthorizeWrite() {
        var report = InventoryCatalogObservationSeriesPolicy.review(List.of(
                new Observation(now,e("A")),
                new Observation(now.plusSeconds(1),e("B")),
                new Observation(now.plusSeconds(2),e("A"))));
        assertTrue(report.observedAba());
        assertFalse(report.authorizedForWarehouseWrite());
        assertTrue(report.metadataChangedWithUnchangedTimestamps());
    }
    @Test void matchingSnapshotsNeverAuthorizeWrite() {
        var report = InventoryCatalogObservationSeriesPolicy.review(List.of(
                new Observation(now,e("A")),new Observation(now.plusSeconds(1),e("A"))));
        assertFalse(report.observedAba());
        assertFalse(report.authorizedForWarehouseWrite());
    }
    @Test void observationOrderMustBeStrict() {
        assertThrows(IllegalArgumentException.class, ()->InventoryCatalogObservationSeriesPolicy.review(List.of(
                new Observation(now,e("A")),new Observation(now,e("B")))));
    }
}
