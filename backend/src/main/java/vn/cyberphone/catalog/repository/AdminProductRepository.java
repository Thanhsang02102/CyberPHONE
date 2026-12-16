/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.catalog.repository;




import vn.cyberphone.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** Truy vấn sản phẩm và Specification phục vụ bảng Quản lý sản phẩm và bộ lọc tìm kiếm. */
public interface AdminProductRepository
extends JpaRepository<Product, Long>,
JpaSpecificationExecutor<Product> {

}
