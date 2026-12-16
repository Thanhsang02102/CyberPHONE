/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "Supplier", schema = "dbo")
public class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Nationalized
    @Column(name = "name", nullable = false, length = 200)
    public String name;

    @Column(name = "phone", length = 20)
    public String phone;

    @Nationalized
    @Column(name = "address", length = 500)
    public String address;

    @Nationalized
    @Column(name = "email", length = 254)
    public String email;

}
