/**
 * Task: S5-08 | Tuấn
 */
package vn.cyberphone.favorite.service.impl;




import vn.cyberphone.catalog.entity.Product;
import vn.cyberphone.catalog.repository.AdminProductRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.favorite.entity.ProductFavorite;
import vn.cyberphone.favorite.entity.ProductFavoriteId;
import vn.cyberphone.favorite.repository.CustomerProductFavoriteRepository;
import vn.cyberphone.favorite.service.CustomerFavoriteService;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CustomerFavoriteServiceImpl implements CustomerFavoriteService {
    private final AdminProductRepository products;
    private final CustomerProductFavoriteRepository favorites;

    // [S5-08] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Tuấn
    public CustomerFavoriteServiceImpl(AdminProductRepository products, CustomerProductFavoriteRepository favorites) {
        this.products = products;
        this.favorites = favorites;
    }

    // [S5-08] Yêu thích sản phẩm | Tuấn
    private static SharedApiException notFound(String text){
        return new SharedApiException(HttpStatus.NOT_FOUND, text);
    }

    // [S5-08] Yêu thích sản phẩm | Tuấn
    private void requireProduct(long id){
        if (products.findById(id).filter(p -> p.active).isEmpty())throw notFound("Sản phẩm không tồn tại");
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-08] Trang Yêu thích: danh sách sản phẩm đã lưu | Tuấn
    public List<Map<String, Object>> favorites(long user) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (ProductFavorite f:favorites.findByIdUserIdOrderByCreatedAtDesc(user)) {
            Product p = products.findById(f.id.productId).orElse(null);
            if (p==null)continue;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("productId", p.id);
            row.put("name", p.name);
            row.put("brand", p.brand);
            row.put("createdAt", f.createdAt);
            out.add(row);
        }
        return out;
    }

    @Override
    @Transactional

    // [S5-08] Nút trái tim Thêm/Bỏ yêu thích sản phẩm | Tuấn
    public void favorite(long user, long product, boolean add) {
        ProductFavoriteId key = new ProductFavoriteId(user, product);
        if (add) {
            requireProduct(product);
            if (!favorites.existsById(key))favorites.saveAndFlush(new ProductFavorite(user, product));
        }
        else favorites.deleteById(key);
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-08] Bảng thống kê sản phẩm được yêu thích | Tuấn
    public List<Map<String, Object>> favoriteStats() {
        Map<Long, Long> stats = new HashMap<>();
        for (ProductFavorite f:favorites.findAll())stats.merge(f.id.productId, 1L, Long::sum);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Product p:products.findAll()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("productId", p.id);
            row.put("name", p.name);
            row.put("favorites", stats.getOrDefault(p.id, 0L));
            out.add(row);
        }
        out.sort(Comparator.<Map<String, Object>>comparingLong(r -> ((Number)r.get("favorites")).longValue())
        .reversed().thenComparing(r -> ((Number)r.get("productId")).longValue()));
        return out;
    }
}
