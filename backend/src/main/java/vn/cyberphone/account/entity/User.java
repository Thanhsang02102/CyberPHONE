/**
 * Task: S1-06 | Trí
 */
package vn.cyberphone.account.entity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;
@Entity
@Table(name = "`User`", schema = "dbo")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Nationalized
    @Column(name = "username", length = 100)
    public String username;

    @Nationalized
    @Column(name = "full_name", nullable = false, length = 150)
    public String fullName;

    @Nationalized
    @Column(name = "email", length = 254)
    public String email;

    @Nationalized
    @Column(name = "password_hash", length = 255)
    public String passwordHash;

    @Column(name = "phone", length = 20)
    public String phone;

    @Column(name = "date_of_birth")
    public LocalDate dateOfBirth;

    @Nationalized
    @Column(name = "gender", length = 20)
    public String gender;

    @Column(name = "auth_provider", nullable = false, length = 30)
    public String authProvider = "LOCAL";

    @Column(name = "is_active", nullable = false)
    public boolean active = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
    name = "UserRole",
    schema = "dbo",
    joinColumns = @JoinColumn(name = "user_id"),
    inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    public Set<Role> roles = new HashSet<>();

    // [S1-06] Quản lý thuộc tính và quan hệ Entity JPA | Trí
    public Long getId() {
        return id;
    }

    // [S1-06] Quản lý thuộc tính và quan hệ Entity JPA | Trí
    public String getUsername() {
        return username;
    }

    // [S1-06] Quản lý thuộc tính và quan hệ Entity JPA | Trí
    public String getEmail() {
        return email;
    }
}
