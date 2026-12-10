package cyberphone.com.warehouse;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import cyberphone.com.warehouse.service.InventoryCatalogFreshnessReviewPolicy;
import cyberphone.com.warehouse.service.InventoryCatalogFreshnessReviewPolicy.*;

class InventoryCatalogFreshnessReviewPolicyTest {
    @Test void aCachedEntityNeverAuthorizesInventoryWrite() {
        var assessment = InventoryCatalogFreshnessReviewPolicy.review(
                new ReadEvidence(ReadSource.FIRST_LEVEL_CACHE,
                        Instant.parse("2026-11-20T08:00:00Z"), true, false, false, false));
        assertFalse(assessment.warehouseWriteAuthorized());
        assertTrue(assessment.concerns().contains(Concern.CACHED_ENTITY));
        assertTrue(assessment.concerns().contains(Concern.NO_CATALOG_ROW_LOCK));
    }
    @Test void evenClaimedFullyProtectedReadIsNotG3Approval() {
        var assessment = InventoryCatalogFreshnessReviewPolicy.review(
                new ReadEvidence(ReadSource.NEW_TRANSACTION_QUERY,
                        Instant.parse("2026-11-20T08:00:00Z"), true, true, true, true));
        assertFalse(assessment.warehouseWriteAuthorized());
        assertTrue(assessment.concerns().contains(Concern.UNOBSERVED_ABA_REMAINS_POSSIBLE));
    }
}
