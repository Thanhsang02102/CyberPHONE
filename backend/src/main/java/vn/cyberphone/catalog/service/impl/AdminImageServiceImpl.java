/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.service.impl;




import vn.cyberphone.catalog.entity.Product;
import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.entity.ProductVariantImage;
import vn.cyberphone.catalog.repository.AdminProductRepository;
import vn.cyberphone.catalog.repository.AdminProductVariantImageRepository;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.catalog.service.AdminImageService;
import vn.cyberphone.exception.SharedApiException;
import java.util.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AdminImageServiceImpl implements AdminImageService {
    private final AdminProductRepository products;
    private final AdminProductVariantRepository variants;
    private final AdminProductVariantImageRepository images;

    // [S2-15] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Gia Anh
    public AdminImageServiceImpl(AdminProductRepository products, AdminProductVariantRepository variants, AdminProductVariantImageRepository images) {
        this.products = products;
        this.variants = variants;
        this.images = images;
    }

    // [S2-15] Quản lý ảnh SKU | Gia Anh
    private static SharedApiException invalid(String text) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, text);
    }

    // [S2-15] Quản lý ảnh SKU | Gia Anh
    private static SharedApiException missing(String text) {
        return new SharedApiException(HttpStatus.NOT_FOUND, text);
    }

    @Override
    @Transactional

    // [S2-15] Danh sách và ô tìm kiếm ảnh trong Quản lý ảnh | Gia Anh
    public List<Map<String, Object>> allImages() {
        Map<Long, ProductVariant> index = new HashMap<>();
        Map<Long, ProductVariantImage> primaryImages = new HashMap<>();
        for (ProductVariant v:variants.findAll()) index.put(v.id, v);
        for (ProductVariantImage image:images.findAll(Sort.by("id").descending())) {
            if (Boolean.TRUE.equals(image.primary)) primaryImages.putIfAbsent(image.productVariantId, image);
        }
        for (ProductVariant variant:index.values()) {
            if (variant.imageUrl == null || variant.imageUrl.isBlank()) continue;
            ProductVariantImage primary = primaryImages.get(variant.id);
            if (primary == null) {
                primary = new ProductVariantImage();
                primary.productVariantId = variant.id;
                primary.imageUrl = variant.imageUrl;
                primary.primary = true;
                primary.sortOrder = 0;
                images.saveAndFlush(primary);
                primaryImages.put(variant.id, primary);
            } else if (!Objects.equals(primary.imageUrl, variant.imageUrl)) {
                primary.imageUrl = variant.imageUrl;
                images.saveAndFlush(primary);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (ProductVariantImage im:images.findAll(Sort.by("id").descending())) {
            Map<String, Object> row = imageRow(im, true);
            ProductVariant variant = index.get(im.productVariantId);
            row.put("sku", variant==null?null:variant.sku);
            result.add(row);
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-15] Xem thư viện ảnh khi mở chi tiết sản phẩm | Gia Anh
    public List<Map<String, Object>> imagesByProduct(long productId) {
        Product product = products.findById(productId).orElse(null);
        if (product==null || !product.active) return List.of();
        List<Map<String, Object>> out = new ArrayList<>();
        for (ProductVariant variant:variants.findByProductIdOrderByIdAsc(productId)) {
            if (!"ACTIVE".equals(variant.status))continue;
            for (ProductVariantImage image:images.findByProductVariantIdOrderBySortOrderAscIdAsc(variant.id)) {
                out.add(imageRow(image, true));
            }
        }
        return out;
    }

    // [S2-15] Quản lý ảnh SKU | Gia Anh
    private static Map<String, Object> imageRow(ProductVariantImage i, boolean withVariant) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", i.id);
        if (withVariant)result.put("variantId", i.productVariantId);
        result.put("imageUrl", i.imageUrl);
        result.put("isPrimary", i.primary);
        result.put("sortOrder", i.sortOrder);
        return result;
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-15] Danh sách ảnh của biến thể SKU | Gia Anh
    public List<Map<String, Object>> images(long variant) {
        return images.findByProductVariantIdOrderByPrimaryDescSortOrderAscIdAsc(variant).stream()
        .map(i -> imageRow(i, false)).toList();
    }

    @Override
    @Transactional

    // [S2-15] Nút Thêm ảnh và chọn ảnh đại diện của SKU | Gia Anh
    public long image(long variantId, String url, boolean primary, int order) {
        if (url==null || url.isBlank() || url.length()>1000 ||
        !(url.startsWith("https://") || url.startsWith("http://")))
        throw invalid("URL ảnh phải là HTTP(S) hợp lệ");
        ProductVariant variant = variants.findById(variantId)
        .orElseThrow(() -> missing("Không tìm thấy SKU"));
        if (primary) {
            for (ProductVariantImage existing:images.findByProductVariantIdOrderBySortOrderAscIdAsc(variantId)) {
                existing.primary = false;
                images.save(existing);
            }
            images.flush();
            // filtered unique index permits at most one primary image
        }
        ProductVariantImage picture = new ProductVariantImage();
        picture.productVariantId = variantId;
        picture.imageUrl = url.trim();
        picture.primary = primary;
        picture.sortOrder = order;
        images.saveAndFlush(picture);
        if (primary) {
            variant.imageUrl = picture.imageUrl;
            variants.saveAndFlush(variant);
        }
        return picture.id;
    }

    @Override
    @Transactional

    // [S2-15] Nút Xóa ảnh SKU; cập nhật ảnh đại diện nếu cần | Gia Anh
    public void deleteImage(long id) {
        ProductVariantImage picture = images.findById(id).orElse(null);
        if (picture==null)return;
        long variantId = picture.productVariantId;
        boolean wasPrimary = Boolean.TRUE.equals(picture.primary);
        images.delete(picture);
        images.flush();
        if (!wasPrimary)return;
        ProductVariant variant = variants.findById(variantId).orElse(null);
        if (variant==null)return;
        List<ProductVariantImage> rest = images.findByProductVariantIdOrderBySortOrderAscIdAsc(variantId);
        if (rest.isEmpty())variant.imageUrl = null;
        else {
            ProductVariantImage first = rest.get(0);
            first.primary = true;
            images.saveAndFlush(first);
            variant.imageUrl = first.imageUrl;
        }
        variants.saveAndFlush(variant);
    }
}
