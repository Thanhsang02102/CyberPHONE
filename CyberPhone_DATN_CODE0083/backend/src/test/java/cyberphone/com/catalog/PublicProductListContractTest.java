package cyberphone.com.catalog;


import cyberphone.com.catalog.restController.PublicProductListRestController;
import cyberphone.com.catalog.service.PublicProductListService;
import cyberphone.com.catalog.service.TrustedPublicImageUrlPolicy;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Maven/JUnit 5 SOURCE ONLY: NOT_RUN; no SQL Server integration claim. */
final class PublicProductListContractTest {
    private final Clock clock=Clock.fixed(Instant.parse("2026-11-19T10:00:00Z"),ZoneOffset.UTC);
    private PublicProductListService.CatalogSnapshot snapshot(String status,boolean withSku,boolean publicCategory){
        var product=new PublicProductListService.ProductRow(10L,2L,"Device","device","Brand","PHONE",status);
        var categories=publicCategory?List.of(new PublicProductListService.CategoryRow(1L,null,"ACTIVE"),
                new PublicProductListService.CategoryRow(2L,1L,"ACTIVE")):
                List.of(new PublicProductListService.CategoryRow(2L,99L,"ACTIVE"));
        List<PublicProductListService.VariantRow> variants=withSku?List.of(
                new PublicProductListService.VariantRow(11L,10L,"ACTIVE",new BigDecimal("100.00"),
                    new BigDecimal("90.00"),LocalDateTime.of(2026,11,19,9,0),LocalDateTime.of(2026,11,19,11,0))):List.of();
        return new PublicProductListService.CatalogSnapshot(List.of(product),categories,variants,List.of());
    }
    private PublicProductListService svc(PublicProductListService.CatalogSnapshot s){
        return new PublicProductListService(()->s,new TrustedPublicImageUrlPolicy(""),clock);
    }
    private PublicProductListService.Query q(){return new PublicProductListService.Query(1,20,null,null,null,null,null);}
    @Test void onlyPublicActiveProductIsVisible(){
        assertEquals(1,svc(snapshot("ACTIVE",true,true)).list(q()).items().size());
        assertEquals(0,svc(snapshot("INACTIVE",true,true)).list(q()).items().size());
    }
    @Test void inactiveAncestorHidesProduct(){
        assertTrue(svc(snapshot("ACTIVE",true,false)).list(q()).items().isEmpty());
    }
    @Test void activeSkuSaleCreatesDecimalPriceRange(){
        var item=svc(snapshot("ACTIVE",true,true)).list(q()).items().get(0);
        assertEquals("90.00",item.priceRange().min());
        assertEquals("90.00",item.priceRange().max());
        assertTrue(item.available());
    }
    @Test void missingActiveSkuHasNullPriceRange(){
        var item=svc(snapshot("ACTIVE",false,true)).list(q()).items().get(0);
        assertNull(item.priceRange());assertFalse(item.available());
    }
    @Test void rejectsUnknownSortAndExcessivePages(){
        assertThrows(IllegalArgumentException.class,
                ()->new PublicProductListService.Query(1,51,null,null,null,null,null));
        assertThrows(IllegalArgumentException.class,
                ()->new PublicProductListService.Query(1,20,null,null,null,null,"internalCostDesc"));
    }
    @Test void controllerUsesAllowlist(){
        var controller=new PublicProductListRestController(svc(snapshot("ACTIVE",true,true)));
        assertEquals(400,controller.getProducts(Map.of("internalCost","1")).getStatusCodeValue());
        assertEquals(200,controller.getProducts(Map.of("page","1","size","20")).getStatusCodeValue());
    }
    @Test void filtersAreBackendEnforced(){
        var service=svc(snapshot("ACTIVE",true,true));
        assertTrue(service.list(new PublicProductListService.Query(1,20,"missing",null,null,null,null)).items().isEmpty());
        assertEquals(1,service.list(new PublicProductListService.Query(1,20,null,2L,"PHONE","Brand",null)).items().size());
    }
}
