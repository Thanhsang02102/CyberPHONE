/**
 * Task: S4-05 | Dũng
 */
package vn.cyberphone.payment.service.impl;




import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.payment.service.SalePaymentListService;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class SalePaymentListServiceImpl implements SalePaymentListService {
    private final SaleOrderRepository orders;

    // [S4-05] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Dũng
    public SalePaymentListServiceImpl(SaleOrderRepository orders) {
        this.orders = orders;
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-05] Bảng thanh toán và bộ lọc Đã thanh toán/Chưa thanh toán | Dũng
    public List<Map<String, Object>> payments(String status) {
        if (status!=null && !status.isBlank() && !Set.of("PAID","UNPAID").contains(status))
        throw new SharedApiException(HttpStatus.BAD_REQUEST,"Trạng thái thanh toán không hợp lệ");
        List<SalesOrder> list = status==null||status.isBlank()
        ? orders.findTop200ByOrderByCreatedAtDescIdDesc()
        : orders.findTop200ByPaymentStatusOrderByCreatedAtDescIdDesc(status);
        List<Map<String, Object>> out = new ArrayList<>();
        for (SalesOrder o:list) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", o.id);
            row.put("customer", o.contactName);
            row.put("phone", o.contactPhone);
            row.put("total", o.totalAmount);
            row.put("paymentMethod", o.paymentMethod);
            row.put("paymentStatus", o.paymentStatus);
            row.put("orderStatus", o.status);
            row.put("createdAt", o.createdAt);
            row.put("paidAt", o.paidAt);
            out.add(row);
        }
        return out;
    }
}
