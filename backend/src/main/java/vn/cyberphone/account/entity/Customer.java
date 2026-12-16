/**
 * Task: S5-04 | Tuấn
 */
package vn.cyberphone.account.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;
@Entity
@Table(name = "Customer", schema = "dbo")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    public User user;

    @Nationalized
    @Column(name = "full_name", nullable = false, length = 150)
    public String fullName;

    @Column(name = "phone", nullable = false, length = 20)
    public String phone;

    @Nationalized
    @Column(name = "address", length = 500)
    public String address;

    // [S5-04] Quản lý thuộc tính và quan hệ Entity JPA | Tuấn
    public User getUser() {
        return user;
    }
}
