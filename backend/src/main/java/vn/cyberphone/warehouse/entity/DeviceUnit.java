/**
 * Task: S4-10 | Sang
 */
package vn.cyberphone.warehouse.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "DeviceUnit", schema = "dbo")
public class DeviceUnit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "product_variant_id", nullable = false)
    public Long productVariantId;

    @Column(name = "imei", length = 20)
    public String imei;

    @Column(name = "serial_number", length = 100)
    public String serialNumber;

    @Nationalized
    @Column(name = "status", nullable = false, length = 30)
    public String status;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

}
