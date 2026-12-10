package cyberphone.com;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import cyberphone.com.account.restController.MeProfileRestController;
import cyberphone.com.cart.restController.SelfCartReadRestController;
import cyberphone.com.catalog.restController.PublicCategoryRestController;
import cyberphone.com.catalog.restController.PublicProductDetailRestController;
import cyberphone.com.catalog.restController.PublicProductListRestController;
import cyberphone.com.catalog.restController.PublicVariantRestController;
import static org.junit.jupiter.api.Assertions.*;

/** CODE0023 source-level Spring annotation contract: no DB required; Maven/JUnit NOT_RUN here. */
class RestControllerNamingContractTest {
    @Test void exactlySixKnownRestControllersKeepGetRoutes() {
        Map<Class<?>,String> expected = Map.of(
            MeProfileRestController.class, "/api/v1/me",
            SelfCartReadRestController.class, "/api/v1/me/cart",
            PublicCategoryRestController.class, "/api/v1/categories",
            PublicProductDetailRestController.class, "/api/v1/products/{productId}",
            PublicProductListRestController.class, "/api/v1/products",
            PublicVariantRestController.class, "/api/v1/variants/{variantId}");
        for (var entry: expected.entrySet()) {
            var type = entry.getKey();
            assertTrue(type.getPackageName().endsWith(".restController"));
            assertTrue(type.getSimpleName().endsWith("RestController"));
            assertNotNull(type.getAnnotation(RestController.class));
            Map<String,Integer> mapping = new HashMap<>();
            for (Method m: type.getDeclaredMethods()) {
                GetMapping get = m.getAnnotation(GetMapping.class);
                if (get == null) continue;
                for (String p: get.value()) mapping.merge(p,1,Integer::sum);
            }
            assertEquals(Map.of(entry.getValue(),1),mapping);
        }
    }
}
