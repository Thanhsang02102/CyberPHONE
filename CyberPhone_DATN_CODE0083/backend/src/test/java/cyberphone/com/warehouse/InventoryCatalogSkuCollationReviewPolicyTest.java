package cyberphone.com.warehouse;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import cyberphone.com.warehouse.service.InventoryCatalogSkuCollationReviewPolicy;
import cyberphone.com.warehouse.service.InventoryCatalogSkuCollationReviewPolicy.*;

/** JUnit source to be run by group; only compile-only verified offline here. */
class InventoryCatalogSkuCollationReviewPolicyTest {
    static SkuSample sample(long variant, String sku) { return new SkuSample(variant, sku); }
    @Test void caseAndAccentCollisionAreReviewHintsNotSqlProof() {
        Review r = InventoryCatalogSkuCollationReviewPolicy.review(List.of(
                sample(10, "SKU-ABC"), sample(11, "sku-abc"), sample(12,"café"), sample(13,"cafe")));
        assertTrue(r.has(Concern.POSSIBLE_CASE_INSENSITIVE_COLLISION));
        assertTrue(r.has(Concern.POSSIBLE_ACCENT_INSENSITIVE_COLLISION));
        assertFalse(r.warehouseWriteAuthorized());
        assertTrue(r.has(Concern.SQL_SERVER_COLLATION_NOT_VERIFIED));
    }
    @Test void skuSameVariantChangedHasDrift() {
        var r = InventoryCatalogSkuCollationReviewPolicy.review(List.of(sample(5,"sku-one"), sample(5,"sku-two")));
        assertTrue(r.has(Concern.REPEATED_VARIANT_SKU_DRIFT));
    }
    @Test void notAuthorizedEvenWhenNoCandidateCollision() {
        var r = InventoryCatalogSkuCollationReviewPolicy.review(List.of(sample(5,"a-1"), sample(6,"b-2")));
        assertFalse(r.warehouseWriteAuthorized());
        assertTrue(r.has(Concern.SQL_SERVER_UNIQUE_INDEX_RUNTIME_NOT_VERIFIED));
    }
    @Test void rejectsMalformedSamplesAndForgedPermission() {
        assertThrows(IllegalArgumentException.class, () -> sample(0,"sku"));
        assertThrows(IllegalArgumentException.class, () -> sample(1,"  "));
        assertThrows(IllegalArgumentException.class, () ->
                new Review(List.of(),2,true));
    }
}
