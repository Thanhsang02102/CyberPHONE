/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;
@Entity
@Table(name = "`Role`", schema = "dbo")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Nationalized
    @Column(name = "role_name", nullable = false, length = 100)
    public String roleName;

    @Nationalized
    @Column(name = "description", length = 500)
    public String description;
}
