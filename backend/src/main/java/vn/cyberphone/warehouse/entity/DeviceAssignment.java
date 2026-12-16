/**
 * Task: S4-10 | Sang
 */
package vn.cyberphone.warehouse.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "DeviceAssignment", schema = "dbo")
public class DeviceAssignment {
    @Id
    @Column(name = "device_unit_id")
    public Long deviceUnitId;

    @Column(name = "order_detail_id", nullable = false)
    public Long orderDetailId;

    @Column(name = "assigned_at", nullable = false)
    public LocalDateTime assignedAt;

}
