/**
 * Task: S2-07 | Gia Anh
 */
package vn.cyberphone.catalog.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;
@Entity
@Table(name = "Category", schema = "dbo")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Nationalized
    @Column(name = "category_name", nullable = false, length = 150)
    public String name;

    @Nationalized
    @Column(name = "description", columnDefinition = "nvarchar(max)")
    public String description;

    // S2_01_add_category_visibility.sql must run before JPA validation.
    @Column(name = "is_active", nullable = false)
    public boolean active = true;

    // [S2-07] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    public Long getId() {
        return id;
    }

    // [S2-07] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    public String getName() {
        return name;
    }

    // [S2-07] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    public boolean isActive() {
        return active;
    }
}
