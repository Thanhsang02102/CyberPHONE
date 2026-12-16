/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "Permission", schema = "dbo")
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "code", nullable = false, length = 60)
    public String code;

    @Nationalized
    @Column(name = "name", nullable = false, length = 120)
    public String name;

    @Column(name = "module", nullable = false, length = 40)
    public String module;

}
