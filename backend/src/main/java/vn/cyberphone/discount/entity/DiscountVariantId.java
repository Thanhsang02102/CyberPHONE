/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.entity;

import java.io.Serializable;
import java.util.Objects;

public class DiscountVariantId implements Serializable {
    public Long discountId;
    public Long productVariantId;
    // [S3-06] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public DiscountVariantId() {
    }
    // [S3-06] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public DiscountVariantId(Long discountId, Long productVariantId){
        this.discountId = discountId;
        this.productVariantId = productVariantId;
    }

    // [S3-06] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    @Override public boolean equals(Object obj){
        if (!(obj instanceof DiscountVariantId o))return false;
        return Objects.equals(discountId, o.discountId)&&Objects.equals(productVariantId, o.productVariantId);
    }

    // [S3-06] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    @Override public int hashCode(){
        return Objects.hash(discountId, productVariantId);
    }
}
