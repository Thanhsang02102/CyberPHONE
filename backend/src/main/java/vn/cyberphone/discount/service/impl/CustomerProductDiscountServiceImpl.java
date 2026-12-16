/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.catalog.entity.Product;
import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminProductRepository;
import vn.cyberphone.common.util.SharedUtcTime;
import vn.cyberphone.discount.entity.Discount;
import vn.cyberphone.discount.entity.DiscountVariant;
import vn.cyberphone.discount.repository.AdminDiscountRepository;
import vn.cyberphone.discount.repository.AdminDiscountVariantRepository;
import vn.cyberphone.discount.service.CustomerProductDiscountService;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CustomerProductDiscountServiceImpl implements CustomerProductDiscountService {
    private final AdminDiscountRepository coupons;
    private final AdminDiscountVariantRepository couponVariants;
    private final AdminProductRepository products;

    // [S3-06] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Gia Anh
    public CustomerProductDiscountServiceImpl(AdminDiscountRepository coupons, AdminDiscountVariantRepository couponVariants, AdminProductRepository products) {
        this.coupons = coupons;
        this.couponVariants = couponVariants;
        this.products = products;
    }

    @Override @Transactional(readOnly = true)

    // [S3-06] Khối ưu đãi áp dụng cho sản phẩm trên trang Chi tiết sản phẩm | Gia Anh
    public List<Map<String, Object>> discounts(long id){
        Product p = products.findById(id).orElse(null);
        if (p==null||!p.active)return List.of();
        Set<Long> variantIds = new HashSet<>();
        for (ProductVariant v:p.variants)if ("ACTIVE".equals(v.status))variantIds.add(v.id);
        LocalDateTime now = SharedUtcTime.nowUtc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Discount d:coupons.findAllByOrderByIdDesc()){
            if (now.isBefore(d.startDate)||now.isAfter(d.endDate))continue;
            Set<Long> eligible = new HashSet<>();
            if ("VARIANT".equals(d.scope)){
                for (DiscountVariant link:couponVariants.findByDiscountId(d.id))if (variantIds.contains(link.productVariantId))eligible.add(link.productVariantId);
                if (eligible.isEmpty())continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("code", d.code);
            row.put("name", d.name);
            row.put("scope", d.scope);
            row.put("discountType", d.discountType);
            row.put("value", d.discountValue);
            row.put("maxAmount", d.maxDiscountAmount);
            row.put("eligibleVariantIds", eligible);
            row.put("endDate", d.endDate);
            result.add(row);
        }
        return result;
    }
}
