package cyberphone.com.catalog.restController;


import cyberphone.com.catalog.service.PublicCategoryService;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Source-only controller unit tests (not MockMvc; real Spring runtime NOT_RUN). */
class PublicCategoryRestControllerTest {
    @Test void returns200AndRequestIdAndPublicItemOnly() {
        PublicCategoryService svc = (page, size, parentId) -> new PublicCategoryService.PageData(
                List.of(new PublicCategoryService.Item("1", null, "Visible", "visible")),
                new PublicCategoryService.Pagination(page, size, 1, 1));
        var result=new PublicCategoryRestController(svc).getCategories(null,null,null);
        assertEquals(200,result.getStatusCode().value());
        var response=(PublicCategoryRestController.Success)result.getBody();
        assertNotNull(response);
        assertNotNull(response.meta().requestId());
        assertEquals("1",response.data().items().get(0).id());
    }
    @Test void rejectsSizeAbove50() {
        PublicCategoryService service = (page, size, parentId) -> {
            throw new IllegalArgumentException("invalid page size");
        };
        var controller=new PublicCategoryRestController(service);
        assertEquals(400,controller.getCategories("1","51",null).getStatusCode().value());
    }
    @Test void failsClosedOnRepositoryFault() {
        PublicCategoryService service = (page, size, parentId) -> {
            throw new IllegalStateException("db error");
        };
        var controller=new PublicCategoryRestController(service);
        assertEquals(500,controller.getCategories(null,null,null).getStatusCode().value());
    }
}
