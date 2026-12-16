/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.discount.entity.Discount;
import vn.cyberphone.discount.entity.DiscountVariant;
import vn.cyberphone.discount.repository.AdminDiscountRepository;
import vn.cyberphone.discount.repository.AdminDiscountVariantRepository;
import vn.cyberphone.discount.service.AdminDiscountService;
import vn.cyberphone.exception.SharedApiException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AdminDiscountServiceImpl implements AdminDiscountService {
    private final AdminDiscountRepository discounts;
    private final AdminDiscountVariantRepository discountVariants;
    private final AdminProductVariantRepository variants;

    // [S3-06] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Gia Anh
    public AdminDiscountServiceImpl(AdminDiscountRepository discounts, AdminDiscountVariantRepository discountVariants, AdminProductVariantRepository variants) {
        this.discounts = discounts;
        this.discountVariants = discountVariants;
        this.variants = variants;
    }

    // [S3-06] Quản lý mã giảm giá | Gia Anh
    private static SharedApiException invalid(String text) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, text);
    }

    // [S3-06] Quản lý mã giảm giá | Gia Anh
    private static SharedApiException missing(String text) {
        return new SharedApiException(HttpStatus.NOT_FOUND, text);
    }

    @Override
    @Transactional(readOnly = true)

    // [S3-06] Danh sách SKU trong ô chọn sản phẩm áp dụng giảm giá | Gia Anh
    public List<Map<String, Object>> discountVariantOptions() {
        List<Map<String, Object>> options = new ArrayList<>();
        for (ProductVariant v : variants.findAll(Sort.by("sku"))) {
            if (!"ACTIVE".equals(v.status) || !v.getProduct().isActive()) continue;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", v.id);
            row.put("label", v.getProduct().getName()+" / "+v.sku);
            options.add(row);
        }
        return options;
    }

    @Override
    @Transactional(readOnly = true)

    // [S3-06] Bảng danh sách và bộ lọc mã giảm giá | Gia Anh
    public List<Map<String, Object>> discounts() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Discount d:discounts.findAllByOrderByIdDesc()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", d.id);
            row.put("code", d.code);
            row.put("name", d.name);
            row.put("scope", d.scope);
            row.put("discountType", d.discountType);
            row.put("value", d.discountValue);
            row.put("maxAmount", d.maxDiscountAmount);
            row.put("startDate", d.startDate);
            row.put("endDate", d.endDate);
            row.put("variantIds", discountVariants.findByDiscountId(d.id).stream().map(x -> x.productVariantId).toList());
            out.add(row);
        }
        return out;
    }

    // [S3-06] Quản lý mã giảm giá | Gia Anh
    private static void validateDiscount(String name, String type, BigDecimal value, BigDecimal max) {
        if (name==null || name.isBlank() || name.length()>200 ||
        !Set.of("PERCENT","AMOUNT").contains(type) || value==null || value.signum()<0 ||
        ("PERCENT".equals(type) && value.compareTo(BigDecimal.valueOf(100))>0) ||
        (max!=null && max.signum()<0)) throw invalid("Giá trị mã giảm không hợp lệ");
    }

    // [S3-06] Quản lý mã giảm giá | Gia Anh
    private static LocalDateTime parseDate(String value) {
        try {
            return LocalDateTime.parse(value);
        }
        catch (Exception ex) {
            throw invalid("Ngày phải theo yyyy-MM-ddTHH:mm:ss");
        }
    }

    @Override
    @Transactional

    // [S3-06] Nút Thêm mã giảm giá | Gia Anh
    public long discount(String code, String name, String scope, String type, BigDecimal value, BigDecimal max, String start, String end, List<Long> variantIds) {
        if (code==null || !code.matches("[A-Za-z0-9_-]{3,50}"))throw invalid("Mã giảm không hợp lệ");
        validateDiscount(name, type, value, max);
        LocalDateTime from = parseDate(start), to = parseDate(end);
        if (to.isBefore(from))throw invalid("Ngày hết hạn trước ngày bắt đầu");
        Discount d = new Discount();
        d.code = code.toUpperCase(Locale.ROOT);
        d.name = name.trim();
        d.scope = scope==null?"ORDER":scope;
        d.discountType = type;
        d.discountValue = value;
        d.maxDiscountAmount = max;
        d.startDate = from;
        d.endDate = to;
        validateScope(d.scope);
        discounts.saveAndFlush(d);
        updateDiscountVariants(d.id, d.scope, variantIds);
        return d.id;
    }

    @Override
    @Transactional

    // [S3-06] Nút Lưu chỉnh sửa mã giảm giá | Gia Anh
    public void updateDiscount(long id, String name, String scope, String type, BigDecimal value, BigDecimal max, String start, String end, List<Long> variantIds) {
        validateDiscount(name, type, value, max);
        LocalDateTime from = parseDate(start), to = parseDate(end);
        if (to.isBefore(from))throw invalid("Ngày hết hạn trước ngày bắt đầu");
        Discount d = discounts.findById(id).orElseThrow(() -> missing("Mã giảm giá không tồn tại"));
        String nextScope = scope==null?d.scope:scope;
        validateScope(nextScope);
        d.scope = nextScope;
        d.name = name.trim();
        d.discountType = type;
        d.discountValue = value;
        d.maxDiscountAmount = max;
        d.startDate = from;
        d.endDate = to;
        discounts.saveAndFlush(d);
        updateDiscountVariants(d.id, d.scope, variantIds);
    }

    // [S3-06] Quản lý mã giảm giá | Gia Anh
    private static void validateScope(String scope){
        if (!Set.of("ORDER","VARIANT").contains(scope))throw invalid("Phạm vi mã chỉ được ORDER hoặc VARIANT");
    }

    // [S3-06] Đồng bộ danh sách SKU được chọn khi lưu mã | Gia Anh
    private void updateDiscountVariants(long id, String scope, List<Long> variantIds){
        List<Long> ids = variantIds==null?List.of():variantIds;
        if (ids.size()>200||ids.stream().anyMatch(Objects::isNull)||new HashSet<>(ids).size()!=ids.size())
        throw invalid("Danh sách SKU bị trùng hoặc không hợp lệ");
        if ("ORDER".equals(scope)&&!ids.isEmpty())throw invalid("Mã toàn đơn không chọn SKU");
        if ("VARIANT".equals(scope)&&ids.isEmpty())throw invalid("Mã theo sản phẩm phải chọn ít nhất một SKU");
        for (Long skuId:ids)if (!variants.existsById(skuId))throw invalid("SKU không tồn tại: "+skuId);
        discountVariants.deleteAll(discountVariants.findByDiscountId(id));
        discountVariants.flush();
        for (Long skuId:ids){
            DiscountVariant link = new DiscountVariant();
            link.discountId = id;
            link.productVariantId = skuId;
            discountVariants.save(link);
        }
        discountVariants.flush();
    }

    @Override
    @Transactional

    // [S3-06] Nút Ngừng mã giảm giá | Gia Anh
    public void stopDiscount(long id) {
        Discount d = discounts.findById(id).orElseThrow(() -> missing("Không tìm thấy mã giảm giá"));
        d.endDate = nowUtc().minusSeconds(1);
        d.startDate = nowUtc().minusDays(1);
        discounts.saveAndFlush(d);
    }
}
