package cyberphone.com.warehouse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.lang.reflect.Constructor;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.catalog.entity.Product;
import cyberphone.com.catalog.entity.ProductVariant;
import cyberphone.com.warehouse.service.InventoryCatalogEvidencePolicy;

/** Future JUnit runtime test. CODE0042 observed checks use separate JDK21 probe. */
public class InventoryCatalogEvidencePolicyTest {
    static <T> T newEntity(Class<T> type) {
        try {Constructor<T> c=type.getDeclaredConstructor();c.setAccessible(true);return c.newInstance();}
        catch(ReflectiveOperationException e) {throw new AssertionError(e);}
    }
    @Test void completeMetadataIsStillNotAuthorizedForWarehouseMutation() {
        ProductVariant variant=newEntity(ProductVariant.class);
        Product product=newEntity(Product.class);
        variant.setId(10L);variant.setProductId(20L);variant.setSkuCode("SKU10");
        variant.setStatus("ACTIVE");variant.setPrice(BigDecimal.TEN);
        variant.setUpdatedAt(LocalDateTime.of(2026,11,20,10,0));
        product.setId(20L);product.setStatus("ACTIVE");product.setProductType("IPHONE");
        product.setUpdatedAt(LocalDateTime.of(2026,11,20,10,0));
        var evidence=InventoryCatalogEvidencePolicy.inspectUnprotectedMetadata(10,variant,product);
        assertTrue(evidence.hasRequiredReviewMetadata());
        assertFalse(evidence.authorizedForWarehouseWrite());
    }
    @Test void rejectsCrossProductLink() {
        ProductVariant variant=newEntity(ProductVariant.class);
        Product product=newEntity(Product.class);
        variant.setId(10L);variant.setProductId(20L);product.setId(21L);
        product.setProductType("IPHONE");
        assertThrows(IllegalStateException.class,()->
                InventoryCatalogEvidencePolicy.inspectUnprotectedMetadata(10,variant,product));
    }
}
