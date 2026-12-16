/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.restController;




import vn.cyberphone.catalog.service.AdminImageService;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class AdminImageRestController {
    private final AdminImageService s;

    // [S2-15] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public AdminImageRestController(AdminImageService s) {
        this.s = s;
    }

    // [S2-15] Dữ liệu gửi từ biểu mẫu | Gia Anh
    public record ImageBody(String url, boolean primary, int sortOrder){
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'IMAGE_MANAGE')")

    // [S2-15] Bảng ảnh và ô tìm kiếm ảnh; GET /admin/images | Gia Anh
    @GetMapping("/admin/images") public List<Map<String, Object>> allImages(){
        return s.allImages();
    }

    // [S2-15] Xem ảnh trong chi tiết sản phẩm; GET /products/{product}/images | Gia Anh
    @GetMapping("/products/{product}/images") public List<Map<String, Object>> productImages(@PathVariable long product){
        return s.imagesByProduct(product);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'IMAGE_MANAGE')")

    // [S2-15] Nút Thêm ảnh/Chọn ảnh đại diện; POST /admin/variants/{variant}/images | Gia Anh
    @PostMapping("/admin/variants/{variant}/images") public Map<String, Long> addImage(@PathVariable long variant, @RequestBody ImageBody b){
        return Map.of("id", s.image(variant, b.url(), b.primary(), b.sortOrder()));
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'IMAGE_MANAGE')")

    // [S2-15] Nút Xóa ảnh SKU (không phải Ẩn biến thể); DELETE /admin/images/{id} | Gia Anh
    @DeleteMapping("/admin/images/{id}") public Map<String, Object> removeImage(@PathVariable long id){
        s.deleteImage(id);
        return Map.of("deleted", true);
    }
}
