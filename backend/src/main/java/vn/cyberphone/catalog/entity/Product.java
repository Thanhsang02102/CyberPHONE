/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.catalog.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;
@Entity
@Table(name = "Product", schema = "dbo")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    public Category category;

    @Nationalized
    @Column(name = "name", nullable = false, length = 200)
    public String name;

    @Nationalized
    @Column(name = "brand", length = 100)
    public String brand;

    @Nationalized
    @Column(name = "description", columnDefinition = "nvarchar(max)")
    public String description;

    @Column(name = "is_active", nullable = false)
    public boolean active = true;

    @OneToMany(mappedBy = "product")
    public List<ProductVariant> variants = new ArrayList<>();

    // Accessor methods are important for Hibernate LAZY association proxies.
    // Do not read public fields of a proxy directly from service code.

    // [S2-08] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    public Long getId() {
        return id;
    }

    // [S2-08] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    public String getName() {
        return name;
    }

    // [S2-08] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    public Category getCategory() {
        return category;
    }

    // [S2-08] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    public boolean isActive() {
        return active;
    }
}
