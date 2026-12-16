package vn.cyberphone.payment.repository;

import vn.cyberphone.payment.entity.SePayWebhookTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SePayWebhookTransactionRepository extends JpaRepository<SePayWebhookTransaction, Long> {
    @Query("select case when count(t) > 0 then true else false end from SePayWebhookTransaction t where t.sepayTransactionId = :transactionId")
    boolean existsBySePayTransactionId(@Param("transactionId") Long sepayTransactionId);
}