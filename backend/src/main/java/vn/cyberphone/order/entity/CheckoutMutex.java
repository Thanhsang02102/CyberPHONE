/**
 * Task: S3-03 | Dũng
 */
package vn.cyberphone.order.entity;

import jakarta.persistence.*;

/** Single-row mutex for transaction-scoped checkout serialization in SQL Server. */
@Entity
@Table(name = "CheckoutMutex", schema = "dbo")
public class CheckoutMutex {
    @Id @Column(name = "id") public Integer id;
}
