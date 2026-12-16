/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.favorite.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.*;

@Embeddable
public class ProductFavoriteId implements Serializable {
    @Column(name = "user_id") public Long userId;
    @Column(name = "product_id") public Long productId;
    // [S2-08] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public ProductFavoriteId() {
    }
    // [S2-08] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public ProductFavoriteId(Long userId, Long productId){
        this.userId = userId;
        this.productId = productId;
    }

    // [S2-08] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    @Override public boolean equals(Object o){
        return o instanceof ProductFavoriteId x && Objects.equals(userId, x.userId) && Objects.equals(productId, x.productId);
    }

    // [S2-08] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    @Override public int hashCode(){
        return Objects.hash(userId, productId);
    }
}
