/**
 * Task: S2-05 | Gia Anh
 */
package vn.cyberphone.catalog.service.impl;




import vn.cyberphone.catalog.dto.CatalogDtos.CategoryResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductDetailResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductSearchCriteria;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductSummaryResponse;
import vn.cyberphone.catalog.entity.Product;
import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminCategoryRepository;
import vn.cyberphone.catalog.repository.AdminProductRepository;
import vn.cyberphone.catalog.service.CustomerCatalogService;
import vn.cyberphone.exception.SharedApiException;
import java.math.BigDecimal;
import java.util.*;

import jakarta.persistence.criteria.*;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CustomerCatalogServiceImpl implements CustomerCatalogService {

    private final AdminProductRepository products;
    private final AdminCategoryRepository categories;

    // [S2-05] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Gia Anh
    public CustomerCatalogServiceImpl(
    AdminProductRepository products,
    AdminCategoryRepository categories) {

        this.products = products;
        this.categories = categories;
    }

    @Override

    // [S2-05] Dropdown chọn danh mục | Gia Anh
    public List<CategoryResponse> getCategories() {
        return categories.findByActiveTrueOrderByNameAsc()
        .stream()
        .map(CustomerCatalogMapper::category)
        .toList();
    }

    @Override

    // [S2-05] Trang Chi tiết sản phẩm | Gia Anh
    public ProductDetailResponse getProductDetail(Long id) {

        Product p = products.findById(id)
        .orElseThrow(() -> new SharedApiException(
        HttpStatus.NOT_FOUND,
        "Sản phẩm không tồn tại"
        ));

        if (!p.active
        || !p.getCategory().isActive()
        || p.variants.stream()
        .noneMatch(v -> "ACTIVE".equals(v.status))) {

            throw new SharedApiException(
            HttpStatus.NOT_FOUND,
            "Sản phẩm không tồn tại"
            );
        }

        return CustomerCatalogMapper.detail(p, true);
    }

    @Override

    // [S2-05] Ô tìm kiếm; bộ lọc danh mục, giá và phân trang sản phẩm | Gia Anh
    public Page<ProductSummaryResponse> searchProducts(
    ProductSearchCriteria criteria,
    String sort,
    Pageable pageable) {

        if (pageable.getPageSize() < 1
        || pageable.getPageSize() > 100
        || pageable.getPageNumber() < 0) {

            throw new SharedApiException(
            HttpStatus.BAD_REQUEST,
            "Trang hoặc kích thước trang không hợp lệ"
            );
        }

        if (criteria.minPrice() != null
        && criteria.minPrice().signum() < 0
        || criteria.maxPrice() != null
        && criteria.maxPrice().signum() < 0
        || criteria.minPrice() != null
        && criteria.maxPrice() != null
        && criteria.minPrice()
        .compareTo(criteria.maxPrice()) > 0) {

            throw new SharedApiException(
            HttpStatus.BAD_REQUEST,
            "Khoảng giá không hợp lệ"
            );
        }

        if (!Set.of(
        "newest",
        "nameAsc",
        "nameDesc",
        "priceAsc",
        "priceDesc"
        ).contains(sort)) {

            throw new SharedApiException(
            HttpStatus.BAD_REQUEST,
            "Kiểu sắp xếp không hợp lệ"
            );
        }

        Specification<Product> spec = (root, query, cb) -> {

            List<Predicate> clauses = new ArrayList<>();

            clauses.add(cb.isTrue(root.get("active")));
            clauses.add(cb.isTrue(root.get("category").get("active")));

            if (criteria.categoryId() != null) {
                clauses.add(cb.equal(
                root.get("category").get("id"),
                criteria.categoryId()
                ));
            }

            if (criteria.q() != null && !criteria.q().isBlank()) {
                clauses.add(cb.like(
                cb.lower(root.get("name")),
                "%" + criteria.q()
                .strip()
                .toLowerCase(Locale.ROOT) + "%"
                ));
            }

            Subquery<Long> exists = query.subquery(Long.class);
            Root<ProductVariant> v = exists.from(ProductVariant.class);

            List<Predicate> variantRules = new ArrayList<>();

            variantRules.add(cb.equal(
            v.get("product").get("id"),
            root.get("id")
            ));

            variantRules.add(cb.equal(
            v.get("status"),
            "ACTIVE"
            ));

            if (criteria.minPrice() != null) {
                variantRules.add(cb.greaterThanOrEqualTo(
                v.get("price"),
                criteria.minPrice()
                ));
            }

            if (criteria.maxPrice() != null) {
                variantRules.add(cb.lessThanOrEqualTo(
                v.get("price"),
                criteria.maxPrice()
                ));
            }

            exists.select(v.get("id"))
            .where(variantRules.toArray(Predicate[]::new));

            clauses.add(cb.exists(exists));

            // Count query must never receive ORDER BY.
            // No JOIN in outer query: pagination stays stable.
            if (!Long.class.equals(query.getResultType())
            && !long.class.equals(query.getResultType())) {

                switch (sort) {

                    case "nameAsc" -> query.orderBy(
                    cb.asc(root.get("name")),
                    cb.asc(root.get("id"))
                    );

                    case "nameDesc" -> query.orderBy(
                    cb.desc(root.get("name")),
                    cb.asc(root.get("id"))
                    );

                    case "priceAsc", "priceDesc" -> {

                        Subquery<BigDecimal> minPrice =                         query.subquery(BigDecimal.class);

                        Root<ProductVariant> pv =                         minPrice.from(ProductVariant.class);

                        minPrice.select(
                        cb.min(pv.<BigDecimal>get("price"))
                        ).where(
                        cb.equal(
                        pv.get("product").get("id"),
                        root.get("id")
                        ),
                        cb.equal(
                        pv.get("status"),
                        "ACTIVE"
                        )
                        );

                        query.orderBy(
                        sort.equals("priceAsc")
                        ? cb.asc(minPrice)
                        : cb.desc(minPrice),
                        cb.asc(root.get("id"))
                        );
                    }

                    default -> query.orderBy(
                    cb.desc(root.get("id"))
                    );
                }
            }

            return cb.and(
            clauses.toArray(Predicate[]::new)
            );
        }
        ;

        return products.findAll(
        spec,
        PageRequest.of(
        pageable.getPageNumber(),
        pageable.getPageSize()
        )
        ).map(CustomerCatalogMapper::summary);
    }
}
