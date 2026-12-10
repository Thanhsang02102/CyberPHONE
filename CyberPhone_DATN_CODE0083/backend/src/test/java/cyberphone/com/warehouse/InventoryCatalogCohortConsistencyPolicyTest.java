package cyberphone.com.warehouse;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import cyberphone.com.warehouse.dto.InventoryCatalogEvidence;
import cyberphone.com.warehouse.service.InventoryCatalogCohortConsistencyPolicy;
import cyberphone.com.warehouse.service.InventoryCatalogCohortConsistencyPolicy.*;
import cyberphone.com.warehouse.service.InventoryCatalogFreshnessReviewPolicy.ReadSource;
import cyberphone.com.warehouse.service.InventoryCatalogFreshnessReviewPolicy.ReadEvidence;

/** Compile-only with JUnit stubs; real JUnit/Spring/SQL Server NOT_RUN. */
class InventoryCatalogCohortConsistencyPolicyTest {
    static final LocalDateTime t=LocalDateTime.of(2026,11,20,17,0);
    static Sample sample(int index,long variant,long product,String sku,String status,String tx) {
        var e = new InventoryCatalogEvidence(variant,product,"PHONE","ACTIVE",status,sku,
                BigDecimal.TEN,null,t,t);
        var r = new ReadEvidence(ReadSource.SAME_TRANSACTION_QUERY,
                Instant.parse("2026-11-20T10:00:00Z").plusSeconds(index),true,false,false,false);
        return new Sample(tx,e,r);
    }
    @Test void crossVariantProductConflict() {
        var report=InventoryCatalogCohortConsistencyPolicy.review(List.of(
                sample(0,1,8,"sku-a","ACTIVE","tx"),
                sample(1,2,8,"sku-b","DISABLED","tx")));
        assertTrue(report.has(Concern.SAME_PRODUCT_METADATA_DISAGREEMENT));
        assertFalse(report.warehouseWriteAuthorized());
    }
    @Test void sameSkuAcrossVariants() {
        var r=InventoryCatalogCohortConsistencyPolicy.review(List.of(
                sample(0,1,8,"same","ACTIVE","tx"),sample(1,2,8,"same","ACTIVE","tx")));
        assertTrue(r.has(Concern.SKU_SHARED_BY_DISTINCT_VARIANTS));
    }
    @Test void differentContextsDoNotAuthorize() {
        var r=InventoryCatalogCohortConsistencyPolicy.review(List.of(
                sample(0,1,8,"a","ACTIVE","tx1"),sample(1,2,8,"b","ACTIVE","tx2")));
        assertTrue(r.has(Concern.MIXED_TRANSACTION_CONTEXT));
        assertTrue(r.has(Concern.NOT_ATOMIC_SQL_SNAPSHOT));
        assertFalse(r.warehouseWriteAuthorized());
    }
    @Test void badTimestampRejected() {
        assertThrows(IllegalArgumentException.class,()->InventoryCatalogCohortConsistencyPolicy.review(
                List.of(sample(0,1,8,"a","ACTIVE","tx"),sample(0,2,8,"b","ACTIVE","tx"))));
    }
    @Test void authorizationCannotBeForged() {
        assertThrows(IllegalArgumentException.class,()->new Report(List.of(),2,2,true));
    }
}
