/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.favorite.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "ProductFavorite", schema = "dbo")
public class ProductFavorite {
    @EmbeddedId public ProductFavoriteId id;
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    public LocalDateTime createdAt;
    // [S2-08] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public ProductFavorite() {
    }
    // [S2-08] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public ProductFavorite(Long userId, Long productId){
        id = new ProductFavoriteId(userId, productId);
    }
}
