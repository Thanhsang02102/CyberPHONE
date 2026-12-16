/**
 * Task: S4-05 | Dũng
 */
package vn.cyberphone.payment.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.payment.entity.PaymentHistory;
import vn.cyberphone.payment.repository.SalePaymentHistoryRepository;
import vn.cyberphone.payment.service.SalePaymentConfirmationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class SalePaymentConfirmationServiceImpl implements SalePaymentConfirmationService {
    private final SaleOrderRepository orders;
    private final SalePaymentHistoryRepository payments;

    // [S4-05] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Dũng
    public SalePaymentConfirmationServiceImpl(SaleOrderRepository orders, SalePaymentHistoryRepository payments) {
        this.orders = orders;
        this.payments = payments;
    }

    // [S4-05] Xác nhận thanh toán | Dũng
    private static SharedApiException missing(String text) {
        return new SharedApiException(HttpStatus.NOT_FOUND, text);
    }

    @Override
    @Transactional

    // [S4-05] Nút Xác nhận đã nhận tiền chuyển khoản ở chi tiết thanh toán | Dũng
    public void confirmTransfer(long actor, long id, String note) {
        SalesOrder order = orders.findLockedById(id).orElseThrow(() -> missing("Không tìm thấy đơn"));
        if (!"BANK_TRANSFER".equals(order.paymentMethod) || !"UNPAID".equals(order.paymentStatus)
        || "CANCELLED".equals(order.status))
        throw new SharedApiException(HttpStatus.CONFLICT,"Không thể xác nhận thanh toán");
        order.paymentStatus = "PAID";
        order.paidAt = nowUtc();
        order.paymentNote = note;
        orders.saveAndFlush(order);
        PaymentHistory event = new PaymentHistory();
        event.orderId = id;
        event.actorUserId = actor;
        event.event = "PAID";
        event.note = note;
        event.createdAt = nowUtc();
        payments.save(event);
    }
}
