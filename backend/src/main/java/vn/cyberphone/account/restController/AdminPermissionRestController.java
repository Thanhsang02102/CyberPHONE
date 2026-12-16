/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.restController;




import vn.cyberphone.account.service.AdminPermissionService;
import vn.cyberphone.exception.SharedApiException;
import java.util.*;

import jakarta.validation.constraints.NotNull;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class AdminPermissionRestController {
    private final AdminPermissionService svc;
    // [S2-12] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public AdminPermissionRestController(AdminPermissionService svc){
        this.svc = svc;
    }

    // [S2-12] REST API phục vụ thao tác tương ứng trên giao diện | Trí
    @GetMapping("/account/permissions") public List<String> mine(Authentication auth){
        return svc.mine(Long.parseLong(auth.getName()));
    }
    @PreAuthorize("@permissionGuard.has(authentication, 'PERMISSION_MANAGE')")

    // [S2-12] Trang Ma trận phân quyền: tải toàn bộ checkbox; GET /admin/permissions | Trí
    @GetMapping("/admin/permissions") public Map<String, Object> matrix(){
        return svc.matrix();
    }
    // [S2-12] REST API phục vụ thao tác tương ứng trên giao diện | Trí
    @PreAuthorize("@permissionGuard.has(authentication, 'PERMISSION_MANAGE')")

    @GetMapping("/admin/permissions/roles/{id}") public List<Map<String, Object>> grants(@PathVariable long id){
        return svc.grants(id);
    }

    // [S2-12] Dữ liệu gửi từ biểu mẫu| Trí
    public record GrantRequest(@NotNull Long permissionId, boolean granted){
    }

    // [S2-12] Dữ liệu gửi từ biểu mẫu| Trí
    public record GrantChange(@NotNull Long roleId, @NotNull Long permissionId, boolean granted){
    }

    // [S2-12] Dữ liệu gửi từ biểu mẫu | Trí
    public record BatchGrants(List<GrantChange> changes){
    }
    @PreAuthorize("@permissionGuard.has(authentication, 'PERMISSION_MANAGE')")
    @PutMapping("/admin/permissions/batch")

    // [S2-12] Nút Lưu nhiều quyền cùng lúc; API PUT /admin/permissions/batch | Trí
    public Map<String, Object> batch(@RequestBody BatchGrants body, Authentication auth){
        if (body == null || body.changes()==null || body.changes().isEmpty() || body.changes().size()>300)
        throw new vn.cyberphone.exception.SharedApiException(org.springframework.http.HttpStatus.BAD_REQUEST,"Danh sách thay đổi không hợp lệ (1-300 ô)");
        long actor = Long.parseLong(auth.getName());
        svc.updateBatch(actor, body.changes().stream().map(c ->         c == null ? null : new AdminPermissionService.GrantChange(c.roleId(), c.permissionId(), c.granted())
        ).toList());
        return Map.of("saved", true,"count", body.changes().size());
    }

    // [S2-12] REST API phục vụ thao tác tương ứng trên giao diện | Trí
    @PreAuthorize("@permissionGuard.has(authentication, 'PERMISSION_MANAGE')")

    @PutMapping("/admin/permissions/roles/{id}") public Map<String, Object> set(@PathVariable long id, @RequestBody GrantRequest req, Authentication auth){
        svc.update(Long.parseLong(auth.getName()), id, req.permissionId(), req.granted());
        return Map.of("saved", true);
    }
}
