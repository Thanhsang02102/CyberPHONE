/**
 * Task: S5-04 | Tuấn
 */
package vn.cyberphone.account.service.impl;




import vn.cyberphone.account.entity.Customer;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.CustomerProfileRepository;
import vn.cyberphone.account.service.ManagerCustomerService;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderRepository;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManagerCustomerServiceImpl implements ManagerCustomerService {
    private final CustomerProfileRepository customers;
    private final SaleOrderRepository orders;
    // [S5-04] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Tuấn
    public ManagerCustomerServiceImpl(CustomerProfileRepository customers, SaleOrderRepository orders) {
        this.customers = customers;
        this.orders = orders;
    }
    @Override @Transactional(readOnly = true)

    // [S5-04] Bảng danh sách khách hàng | Tuấn
    public List<Map<String, Object>> customers() {
        Map<Long, List<SalesOrder>> byCustomer = orders.findAll().stream()
        .collect(Collectors.groupingBy(o -> o.customerId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Customer c:customers.findAll()) result.add(row(c, byCustomer.getOrDefault(c.id, List.of())));
        result.sort((a, b) -> Long.compare((Long)b.get("id"), (Long)a.get("id")));
        return result;
    }
    @Override @Transactional(readOnly = true)

    // [S5-04] Nút Xem chi tiết khách hàng | Tuấn
    public Map<String, Object> customer(long id) {
        Customer c = customers.findById(id).orElseThrow(() -> new SharedApiException(HttpStatus.NOT_FOUND,"Không tìm thấy khách hàng"));
        List<SalesOrder> history = orders.findAll().stream().filter(o -> Objects.equals(o.customerId, id))
        .sorted(Comparator.comparing((SalesOrder o) -> o.createdAt).reversed()).toList();
        Map<String, Object> result = row(c, history);
        List<Map<String, Object>> orderRows = new ArrayList<>();
        for (SalesOrder o:history){
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("id", o.id);
            r.put("status", o.status);
            r.put("paymentStatus", o.paymentStatus);
            r.put("total", o.totalAmount);
            r.put("createdAt", o.createdAt);
            orderRows.add(r);
        }
        result.put("orders", orderRows);
        return result;
    }

    // [S5-04] Xử lý chức năng row của ManagerCustomer | Tuấn
    private Map<String, Object> row(Customer c, List<SalesOrder> orderList) {
        BigDecimal paid = orderList.stream().filter(o -> "PAID".equals(o.paymentStatus) && !"CANCELLED".equals(o.status))
        .map(o -> o.totalAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        long completed = orderList.stream().filter(o -> "COMPLETED".equals(o.status)).count();
        String level = completed>=5||paid.compareTo(BigDecimal.valueOf(50000000))>=0?"VIP":
        completed>=2||paid.compareTo(BigDecimal.valueOf(20000000))>=0?"THAN_THIET":"THUONG";
        User u = c.getUser();
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("id", c.id);
        r.put("userId", u==null?null:u.id);
        r.put("username", u==null?null:u.getUsername());
        r.put("email", u==null?null:u.getEmail());
        r.put("fullName", c.fullName);
        r.put("phone", c.phone);
        r.put("address", c.address);
        r.put("orderCount", orderList.size());
        r.put("completedOrders", completed);
        r.put("paidTotal", paid);
        r.put("tier", level);
        return r;
    }
}
