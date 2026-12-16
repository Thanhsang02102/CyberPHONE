/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.service.impl;




import vn.cyberphone.catalog.entity.ProductSpecification;
import vn.cyberphone.catalog.repository.AdminProductRepository;
import vn.cyberphone.catalog.repository.AdminProductSpecificationRepository;
import vn.cyberphone.catalog.service.CustomerProductSpecificationService;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CustomerProductSpecificationServiceImpl implements CustomerProductSpecificationService {
    private final AdminProductSpecificationRepository specs;
    private final AdminProductRepository products;

    // [S2-15] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Gia Anh
    public CustomerProductSpecificationServiceImpl(AdminProductSpecificationRepository specs, AdminProductRepository products) {
        this.specs = specs;
        this.products = products;
    }

    @Override @Transactional(readOnly = true)

    // [S2-15] Tab Thông số kỹ thuật trên trang Chi tiết sản phẩm | Gia Anh
    public List<Map<String, Object>> specifications(long id){
        if (!products.existsById(id))return List.of();
        List<Map<String, Object>> result = new ArrayList<>();
        for (ProductSpecification s:specs.findByProductIdOrderBySortOrderAscIdAsc(id)){
            result.add(Map.of("label", s.label,"value", s.value));
        }
        return result;
    }
}
