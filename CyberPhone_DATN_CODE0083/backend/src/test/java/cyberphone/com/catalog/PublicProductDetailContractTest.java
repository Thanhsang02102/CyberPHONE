package cyberphone.com.catalog;


import cyberphone.com.catalog.restController.PublicProductDetailRestController;
import cyberphone.com.catalog.service.PublicProductDetailService;
import cyberphone.com.catalog.service.TrustedPublicImageUrlPolicy;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Maven/JUnit source only — NOT_RUN in this environment. */
final class PublicProductDetailContractTest {
    private static final Clock FIXED=Clock.fixed(Instant.parse("2026-11-19T10:00:00Z"), ZoneOffset.UTC);
    private static final PublicProductDetailService.CategoryRow CAT =
        new PublicProductDetailService.CategoryRow(1L,null,"Phone","phone","ACTIVE");
    private static PublicProductDetailService.VariantRow sku(String status) {
        return new PublicProductDetailService.VariantRow(2L,3L,"SKU","Blue",status,
            new BigDecimal("150.00"),null,null,null);
    }
    private static PublicProductDetailService.ProductSnapshot snapshot(String status, long categoryId,
            List<PublicProductDetailService.VariantRow> skus, List<PublicProductDetailService.ImageRow> images) {
        return new PublicProductDetailService.ProductSnapshot(3L,categoryId,"Device","device","Brand","IPHONE",status,
                List.of(CAT),skus,images);
    }
    private static PublicProductDetailService service(PublicProductDetailService.ProductSnapshot s,String hosts) {
        return new PublicProductDetailService(id->Optional.of(s),new TrustedPublicImageUrlPolicy(hosts),FIXED);
    }
    @Test void activeProductIsVisible() {
        var p=service(snapshot("ACTIVE",1,List.of(sku("ACTIVE")),List.of()),"").get(3);
        assertEquals("3",p.id());assertEquals("150.00",p.variants().get(0).displayPrice());
    }
    @Test void inactiveProductIsNotFound() {
        assertThrows(PublicProductDetailService.NotFound.class,
            ()->service(snapshot("INACTIVE",1,List.of(sku("ACTIVE")),List.of()),"").get(3));
    }
    @Test void missingAncestorIsNotFound() {
        assertThrows(PublicProductDetailService.NotFound.class,
            ()->service(snapshot("ACTIVE",99,List.of(sku("ACTIVE")),List.of()),"").get(3));
    }
    @Test void inactiveSkuIsNotExposed() {
        assertTrue(service(snapshot("ACTIVE",1,List.of(sku("INACTIVE")),List.of()),"").get(3).variants().isEmpty());
    }
    @Test void noTrustedImageHostsMeansNoImages() {
        var image=new PublicProductDetailService.ImageRow(4L,3L,null,"https://cdn.example.com/a.png","Alt",0,true);
        assertTrue(service(snapshot("ACTIVE",1,List.of(),List.of(image)),"").get(3).images().isEmpty());
    }
    @Test void trustedHostPermitsOnlyScopedPublicImage() {
        var image=new PublicProductDetailService.ImageRow(4L,3L,null,"https://cdn.example.com/a.png","Alt",0,true);
        assertEquals(1,service(snapshot("ACTIVE",1,List.of(),List.of(image)),"cdn.example.com").get(3).images().size());
    }
    @Test void untrustedHostAndQueryAreDenied() {
        var policy=new TrustedPublicImageUrlPolicy("cdn.example.com");
        assertFalse(policy.isPublic("https://evil.example.com/a.png"));
        assertFalse(policy.isPublic("https://cdn.example.com/a.png?token=secret"));
    }
    @Test void controllerRejectsInvalidIds() {
        var controller=new PublicProductDetailRestController(service(snapshot("ACTIVE",1,List.of(),List.of()),""));
        assertEquals(400,controller.getProduct("-1").getStatusCodeValue());
        assertEquals(200,controller.getProduct("3").getStatusCodeValue());
    }
}
