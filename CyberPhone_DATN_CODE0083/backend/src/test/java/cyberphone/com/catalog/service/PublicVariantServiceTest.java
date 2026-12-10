package cyberphone.com.catalog.service;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Maven/JUnit5 source only; not executed in CODE0016 environment. */
class PublicVariantServiceTest {
    private static final Clock TIME = Clock.fixed(Instant.parse("2026-11-19T10:00:00Z"), ZoneOffset.UTC);
    private static PublicVariantService.VariantSnapshot sample() {
        return new PublicVariantService.VariantSnapshot(1L,2L,"SKU-A","Blue","ACTIVE","ACTIVE",3L,
            new BigDecimal("120.00"),new BigDecimal("100.00"),
            LocalDateTime.of(2026,11,19,9,0),LocalDateTime.of(2026,11,19,11,0),
            List.of(new PublicVariantService.CategoryRow(3L,null,"ACTIVE")),
            List.of(new PublicVariantService.AttributeRow("COLOR","Blue")));
    }
    @Test void salePriceWithinWindow() {
        var service=new PublicVariantService(id->Optional.of(sample()),TIME);
        assertEquals("100.00",service.get(1).displayPrice());
        assertEquals("1",service.get(1).id());
    }
    @Test void notFoundDoesNotLeakHiddenVariant() {
        var base=sample();
        var hidden=new PublicVariantService.VariantSnapshot(base.id(),base.productId(),base.skuCode(),
            base.variantName(),"INACTIVE","ACTIVE",base.categoryId(),base.price(),base.salePrice(),
            base.saleStartAt(),base.saleEndAt(),base.activeCategories(),base.attributes());
        assertThrows(PublicVariantService.NotFound.class,()->new PublicVariantService(id->Optional.of(hidden),TIME).get(1));
    }
    @Test void missingVariant() {
        assertThrows(PublicVariantService.NotFound.class,()->new PublicVariantService(id->Optional.empty(),TIME).get(1));
    }
    @Test void invalidId() {
        assertThrows(IllegalArgumentException.class,()->new PublicVariantService(id->Optional.empty(),TIME).get(0));
    }
}
