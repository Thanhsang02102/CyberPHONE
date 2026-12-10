package cyberphone.com.catalog.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import cyberphone.com.catalog.entity.Category;
import cyberphone.com.catalog.repository.CategoryRepository;
import cyberphone.com.catalog.service.impl.PublicCategoryServiceImpl;
import java.util.List;
import org.junit.jupiter.api.Test;

class PublicCategoryServiceTest {
    static Category row(long id, Long parent, String status) {
        Category category = new Category();
        category.setId(id);
        category.setParentId(parent);
        category.setName("Name " + id);
        category.setSlug("slug-" + id);
        category.setStatus(status);
        return category;
    }

    static PublicCategoryService service(Category... rows) {
        CategoryRepository repository = mock(CategoryRepository.class);
        when(repository.findAllByStatus("ACTIVE")).thenReturn(List.of(rows));
        return new PublicCategoryServiceImpl(repository);
    }

    @Test void hidesInactiveAncestors() {
        var svc = service(row(1, null, "ACTIVE"), row(2, 1L, "ACTIVE"), row(3, 4L, "ACTIVE"));
        assertEquals(List.of("1","2"),svc.list(1,20,null).items().stream().map(PublicCategoryService.Item::id).toList());
    }

    @Test void hidesSelfParentAndCycle() {
        var svc = service(row(1, 1L, "ACTIVE"), row(2, 3L, "ACTIVE"), row(3, 2L, "ACTIVE"));
        assertTrue(svc.list(1,20,null).items().isEmpty());
    }

    @Test void filtersVisibleDirectChildrenAndUsesStringIds() {
        var svc = service(row(100, null, "ACTIVE"), row(101, 100L, "ACTIVE"), row(102, 101L, "ACTIVE"));
        var result=svc.list(1,20,100L);
        assertEquals(1,result.items().size());
        assertEquals("101",result.items().get(0).id());
        assertEquals("100",result.items().get(0).parentId());
    }

    @Test void validatesPaginationAndPreventsOutOfRangeOverflow() {
        var svc = service(row(1, null, "ACTIVE"));
        assertThrows(IllegalArgumentException.class,()->svc.list(1,51,null));
        assertThrows(IllegalArgumentException.class,()->svc.list(0,20,null));
        assertTrue(svc.list(Integer.MAX_VALUE,50,null).items().isEmpty());
    }

    @Test void rejectsCorruptedSourcesInsteadOfLeakingRows() {
        var svc = service(row(1, null, "ACTIVE"), row(1, null, "ACTIVE"));
        assertThrows(IllegalStateException.class,()->svc.list(1,20,null));
    }
}
