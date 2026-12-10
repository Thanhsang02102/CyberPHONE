package cyberphone.com.catalog.service;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** JUnit 5 SOURCE ONLY; not executed by Maven in authoring environment. */
final class BoundedPublicProductPagerTest {
    private static final Clock NOW = Clock.fixed(Instant.parse("2026-11-19T10:00:00Z"), ZoneOffset.UTC);
    private static final TrustedPublicImageUrlPolicy SAFE = new TrustedPublicImageUrlPolicy("");

    static class FixedBatchSource implements PublicProductListService.BoundedSnapshotSource {
        final List<PublicProductListService.ProductRow> products;
        int loadAllCalls;
        FixedBatchSource(int count) {
            var rows = new ArrayList<PublicProductListService.ProductRow>();
            for (long id = 1; id <= count; id++) {
                rows.add(new PublicProductListService.ProductRow(id, 1L, "Phone " + id,
                        "phone-" + id, "Brand", "PHONE", "ACTIVE"));
            }
            products = List.copyOf(rows);
        }
        public PublicProductListService.CatalogSnapshot load() {
            loadAllCalls++;
            return new PublicProductListService.CatalogSnapshot(products, loadActiveCategories(), List.of(), List.of());
        }
        public List<PublicProductListService.CategoryRow> loadActiveCategories() {
            return List.of(new PublicProductListService.CategoryRow(1L, null, "ACTIVE"));
        }
        public List<PublicProductListService.ProductRow> loadActiveProductPage(int page, int size, boolean descending) {
            var rows = new ArrayList<>(products);
            if (descending) Collections.reverse(rows);
            int from = page * size;
            return from >= rows.size() ? List.of() : rows.subList(from, Math.min(from + size, rows.size()));
        }
        public List<PublicProductListService.VariantRow> loadActiveVariantsForIds(Collection<Long> ids) {return List.of();}
        public List<PublicProductListService.ImageRow> loadImagesForIds(Collection<Long> ids) {return List.of();}
    }
    @Test void scansWithoutFullReadAndPaginatesVisibleResults() {
        var source = new FixedBatchSource(112);
        var service = new PublicProductListService(source, SAFE, NOW);
        var result = service.list(new PublicProductListService.Query(3, 20, null, null, null, null, "idAsc"));
        assertEquals(112, result.pagination().totalItems());
        assertEquals(6, result.pagination().totalPages());
        assertEquals("41", result.items().get(0).id());
        assertEquals("60", result.items().get(19).id());
        assertEquals(0, source.loadAllCalls);
    }
    @Test void descendingIdPagesAgreeWithFullSnapshot() {
        var source = new FixedBatchSource(125);
        var bounded = new PublicProductListService(source, SAFE, NOW);
        var full = new PublicProductListService(() -> source.load(), SAFE, NOW);
        var query = new PublicProductListService.Query(2, 25, null, null, null, null, "idDesc");
        assertEquals(full.list(query), bounded.list(query));
    }
    @Test void nameSortingUsesLegacySourceUntilDbCollationVerified() {
        var source = new FixedBatchSource(8);
        new PublicProductListService(source, SAFE, NOW)
            .list(new PublicProductListService.Query(1, 20, null, null, null, null, "nameAsc"));
        assertEquals(1, source.loadAllCalls);
    }
    @Test void badStatusInPageFailsClosed() {
        var src = new FixedBatchSource(1) {
            @Override public List<PublicProductListService.ProductRow> loadActiveProductPage(int p,int size,boolean desc) {
                return p == 0 ? List.of(new PublicProductListService.ProductRow(1L,1L,"Phone","phone","B","PHONE","INACTIVE")) : List.of();
            }
        };
        assertThrows(IllegalStateException.class, () -> new PublicProductListService(src, SAFE, NOW)
            .list(new PublicProductListService.Query(1, 20, null, null, null, null, null)));
    }
}
