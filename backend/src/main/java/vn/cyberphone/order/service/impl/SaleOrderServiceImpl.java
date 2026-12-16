/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.account.entity.Customer;
import vn.cyberphone.account.repository.CustomerProfileRepository;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.entity.OrderDetail;
import vn.cyberphone.order.entity.OrderStatusHistory;
import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderDetailRepository;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.order.repository.SaleOrderStatusHistoryRepository;
import vn.cyberphone.order.service.SaleOrderService;
import vn.cyberphone.payment.entity.PaymentHistory;
import vn.cyberphone.payment.repository.SalePaymentHistoryRepository;
import vn.cyberphone.warehouse.entity.DeviceAssignment;
import vn.cyberphone.warehouse.entity.DeviceUnit;
import vn.cyberphone.warehouse.repository.WarehouseDeviceAssignmentRepository;
import vn.cyberphone.warehouse.repository.WarehouseDeviceUnitRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class SaleOrderServiceImpl implements SaleOrderService {
    private final CustomerProfileRepository customers;
    private final AdminProductVariantRepository variants;
    private final SaleOrderRepository orders;
    private final SaleOrderDetailRepository orderDetails;
    private final SaleOrderStatusHistoryRepository histories;
    private final WarehouseDeviceUnitRepository devices;
    private final WarehouseDeviceAssignmentRepository assignments;
    private final SalePaymentHistoryRepository payments;

    // [S4-01] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Dũng
    public SaleOrderServiceImpl(CustomerProfileRepository customers, AdminProductVariantRepository variants, SaleOrderRepository orders, SaleOrderDetailRepository orderDetails, SaleOrderStatusHistoryRepository histories, WarehouseDeviceUnitRepository devices, WarehouseDeviceAssignmentRepository assignments, SalePaymentHistoryRepository payments) {
        this.customers = customers;
        this.variants = variants;
        this.orders = orders;
        this.orderDetails = orderDetails;
        this.histories = histories;
        this.devices = devices;
        this.assignments = assignments;
        this.payments = payments;
    }

    // [S4-01] Kiểm tra yêu cầu đổi trạng thái đơn | Dũng
    private static SharedApiException invalid(String text) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, text);
    }

    // [S4-01] Từ chối thao tác đơn hàng không hợp lệ | Dũng
    private static SharedApiException conflict(String text) {
        return new SharedApiException(HttpStatus.CONFLICT, text);
    }

    // [S4-07] Xác thực mã truy cập đơn khách | Dũng
    public static String sha256(String input) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        }
        catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    // [S4-07] Hiển thị chi tiết đơn và lịch sử trạng thái | Dũng
    private Map<String, Object> rawDetail(long id) {
        SalesOrder order = orders.findById(id)
        .orElseThrow(() -> new SharedApiException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng"));
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", order.id);
        row.put("status", order.status);
        row.put("contactName", order.contactName);
        row.put("phone", order.contactPhone);
        row.put("address", order.shippingAddress);
        row.put("fulfillment", order.fulfillmentMethod);
        row.put("paymentMethod", order.paymentMethod);
        row.put("paymentStatus", order.paymentStatus);
        row.put("shippingFee", order.shippingFee);
        row.put("paidAt", order.paidAt);
        row.put("subtotal", order.subtotal);
        row.put("discount", order.orderDiscountTotal);
        row.put("total", order.totalAmount);
        row.put("createdAt", order.createdAt);
        List<Map<String, Object>> lineResponses = new ArrayList<>();
        for (OrderDetail line : orderDetails.findByOrderIdOrderByIdAsc(id)) {
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("variantId", line.productVariantId);
            details.put("sku", line.snapshotSku);
            details.put("productName", line.snapshotProductName);
            details.put("quantity", line.quantity);
            details.put("price", line.unitPrice);
            details.put("lineTotal", line.unitPrice.multiply(BigDecimal.valueOf(line.quantity)));
            lineResponses.add(details);
        }
        row.put("lines", lineResponses);
        List<Map<String, Object>> historyRows = new ArrayList<>();
        for (OrderStatusHistory history : histories.findByOrderIdOrderByIdAsc(id)) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("fromStatus", history.fromStatus);
            item.put("toStatus", history.toStatus);
            item.put("note", history.note);
            item.put("changedAt", history.changedAt);
            historyRows.add(item);
        }
        row.put("history", historyRows);
        return row;
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-07] Nút Xem chi tiết đơn khách/nhân viên | Dũng
    public Map<String, Object> detail(long id, Long userId, boolean staff, String guestAccessToken) {
        if (!staff) {
            SalesOrder order = orders.findById(id)
            .orElseThrow(() -> new SharedApiException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng"));
            if (userId != null) {
                Customer customer = customers.findById(order.customerId).orElse(null);
                if (customer==null || customer.getUser()==null || !userId.equals(customer.getUser().getId()))
                throw new SharedApiException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng");
            }
            else {
                if (guestAccessToken==null || guestAccessToken.length()<30 || order.guestAccessHash==null ||
                !MessageDigest.isEqual(order.guestAccessHash.getBytes(StandardCharsets.UTF_8),
                sha256(guestAccessToken).getBytes(StandardCharsets.UTF_8))) {
                    throw new SharedApiException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng");
                }
            }
        }
        return rawDetail(id);
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-07] Trang Đơn hàng của tôi và danh sách đơn | Dũng
    public List<Map<String, Object>> mine(long userId) {
        Customer customer = customers.findByUserId(userId).orElse(null);
        if (customer==null) return List.of();
        List<Map<String, Object>> out = new ArrayList<>();
        for (SalesOrder order : orders.findTop100ByCustomerIdInOrderByCreatedAtDescIdDesc(List.of(customer.id))) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", order.id);
            row.put("status", order.status);
            row.put("total", order.totalAmount);
            row.put("createdAt", order.createdAt);
            out.add(row);
        }
        return out;
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-04] Bảng Đơn hàng nhân viên và bộ lọc trạng thái | Dũng
    public List<Map<String, Object>> staffOrders(String status) {
        List<SalesOrder> data = status==null || status.isBlank()
        ? orders.findTop200ByOrderByCreatedAtDescIdDesc()
        : orders.findTop200ByStatusOrderByCreatedAtDescIdDesc(status);
        List<Map<String, Object>> out = new ArrayList<>();
        for (SalesOrder o : data) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", o.id);
            row.put("status", o.status);
            row.put("contactName", o.contactName);
            row.put("phone", o.contactPhone);
            row.put("fulfillment", o.fulfillmentMethod);
            row.put("total", o.totalAmount);
            row.put("paymentMethod", o.paymentMethod);
            row.put("paymentStatus", o.paymentStatus);
            row.put("createdAt", o.createdAt);
            out.add(row);
        }
        return out;
    }

    /** Chỉ hủy đơn chưa thanh toán và chưa giao; khóa đơn trước khi hoàn trả tồn. */
    @Override
    @Transactional

    // [S4-07] Nút Hủy đơn và nhập lý do hủy | Dũng
    public Map<String, Object> cancelMine(long orderId, long userId, String reason) {
        if (userId <= 0) throw new SharedApiException(HttpStatus.UNAUTHORIZED,"Cần đăng nhập");
        if (reason == null || reason.strip().length() < 5 || reason.strip().length() > 500)
        throw invalid("Lý do hủy phải từ 5 đến 500 ký tự");
        SalesOrder order = orders.findLockedById(orderId)
        .orElseThrow(() -> new SharedApiException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng"));
        Customer customer = customers.findById(order.customerId).orElse(null);
        if (customer == null || customer.getUser() == null || !Objects.equals(customer.getUser().getId(), userId))
        throw new SharedApiException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng");
        if (!Set.of("PENDING","CONFIRMED").contains(order.status))
        throw conflict("Đơn đã chuyển xử lý, vui lòng liên hệ nhân viên để yêu cầu hủy");
        if (!"UNPAID".equals(order.paymentStatus))
        throw conflict("Đơn đã thanh toán, cần nhân viên xác minh hoàn tiền trước khi hủy");
        String from = order.status;
        releaseAllReservations(orderId);
        order.status = "CANCELLED";
        orders.saveAndFlush(order);
        recordHistory(orderId, from,"CANCELLED", userId,"Khách hủy: "+reason.strip());
        histories.flush();
        return rawDetail(orderId);
    }

    @Override
    @Transactional

    // [S4-01] Nút Xác nhận/Chuẩn bị/Giao/Hoàn tất/Hủy đơn | Dũng
    public Map<String, Object> transition(long orderId, String action, String note, long actorId) {
        SalesOrder order = orders.findLockedById(orderId)
        .orElseThrow(() -> new SharedApiException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng"));
        String current = order.status;
        if (action == null) throw invalid("Thao tác không hợp lệ");
        String next = switch (action.toUpperCase(Locale.ROOT)) {
            case "CONFIRM" -> "PENDING".equals(current) ? "CONFIRMED" : null;
            case "PREPARE" -> "CONFIRMED".equals(current) ? "PREPARING" : null;
            case "FULFILL" -> "PREPARING".equals(current)
            ? ("PICKUP".equals(order.fulfillmentMethod) ? "PICKUP_READY" : "SHIPPED") : null;
            case "COMPLETE" -> Set.of("SHIPPED","PICKUP_READY").contains(current) ? "COMPLETED" : null;
            case "CANCEL" -> Set.of("PENDING","CONFIRMED","PREPARING").contains(current) ? "CANCELLED" : null;
            default -> null;
        }
        ;
        if (next == null) throw conflict("Không thể " + action + " từ trạng thái " + current);
        if ("CANCELLED".equals(next) && (note==null || note.strip().length()<5))
        throw invalid("Vui lòng nhập lý do hủy đơn (tối thiểu 5 ký tự)");
        if ("CANCELLED".equals(next)) {
            if ("PAID".equals(order.paymentStatus))
            throw conflict("Đơn đã thanh toán: cần quy trình hoàn tiền trước khi hủy");
            releaseAllReservations(orderId);
        }
        if ("FULFILL".equalsIgnoreCase(action)) {
            consumeOrderReservation(order);
        }
        order.status = next;
        if ("COMPLETED".equals(next) && "COD".equals(order.paymentMethod)
        && "UNPAID".equals(order.paymentStatus)) {
            order.paymentStatus = "PAID";
            order.paidAt = nowUtc();
            order.paymentNote = "COD đã thu";
            PaymentHistory paid = new PaymentHistory();
            paid.orderId = orderId;
            paid.actorUserId = actorId;
            paid.event = "PAID";
            paid.note = "COD hoàn tất và xác nhận đã thu tiền";
            paid.createdAt = nowUtc();
            payments.save(paid);
        }
        orders.saveAndFlush(order);
        recordHistory(orderId, current, next, actorId, note);
        histories.flush();
        return rawDetail(orderId);
    }

    // [S4-01] Hoàn trả tồn đã giữ sau nút Hủy đơn | Dũng
    private void releaseAllReservations(long orderId) {
        Map<Long, Integer> qty = new TreeMap<>();
        for (OrderDetail item : orderDetails.findByOrderIdOrderByIdAsc(orderId)) {
            qty.merge(item.productVariantId, item.quantity, Integer::sum);
        }
        if (qty.isEmpty()) throw conflict("Đơn không có chi tiết để giải phóng tồn");
        for (var item : qty.entrySet()) {
            if (variants.releaseReservation(item.getKey(), item.getValue()) != 1)
            throw conflict("Không thể giải phóng đầy đủ tồn giữ chỗ");
        }
    }

    // [S4-01] Trừ tồn vật lý theo lượng đã giữ khi đơn được giao | Dũng
    private void consumeOrderReservation(SalesOrder order) {
        List<OrderDetail> lines = orderDetails.findByOrderIdOrderByIdAsc(order.id);
        if (lines.isEmpty()) throw conflict("Đơn không có chi tiết sản phẩm");
        Map<Long, Integer> quantities = new TreeMap<>();
        for (OrderDetail line : lines) {
            quantities.merge(line.productVariantId, line.quantity, Math::addExact);
        }
        for (var item : quantities.entrySet()) {
            if (variants.issueReserved(item.getKey(), item.getValue()) != 1)
            throw conflict("Không đủ tồn đã giữ cho SKU " + item.getKey());
        }
        assignTrackedDevices(lines);
    }

    // [S4-01] Gán IMEI tự động khi giao đơn hàng | Dũng
    private void assignTrackedDevices(List<OrderDetail> lines) {
        // A variant is considered serialized if ANY historical DeviceUnit exists.
        // Lock and assign available units by id, failing atomically when insufficient.
        List<OrderDetail> sorted = new ArrayList<>(lines);
        sorted.sort(Comparator.comparing(d -> d.productVariantId));
        for (OrderDetail line : sorted) {
            if (devices.countByProductVariantId(line.productVariantId) == 0) continue;
            List<DeviceUnit> candidates = devices.findByProductVariantIdAndStatusOrderByIdAsc(
            line.productVariantId,"IN_STOCK");
            if (candidates.size() < line.quantity)
            throw conflict("Không đủ IMEI/serial khả dụng cho SKU " + line.productVariantId);
            int assigned = 0;
            for (DeviceUnit candidate : candidates) {
                if (assigned == line.quantity) break;
                DeviceUnit unit = devices.findLockedById(candidate.id)
                .orElseThrow(() -> conflict("Thiết bị không tồn tại"));
                if (!"IN_STOCK".equals(unit.status)) continue;
                if (assignments.existsById(unit.id)) throw conflict("IMEI đã gán cho đơn khác");
                unit.status = "SOLD";
                devices.save(unit);
                DeviceAssignment link = new DeviceAssignment();
                link.deviceUnitId = unit.id;
                link.orderDetailId = line.id;
                link.assignedAt = nowUtc();
                assignments.save(link);
                assigned++;
            }
            if (assigned != line.quantity)
            throw conflict("Không thể phân bổ đủ IMEI cho SKU " + line.productVariantId);
        }
        devices.flush();
        assignments.flush();
    }

    // [S4-01] Ghi lịch sử thay đổi trạng thái đơn | Dũng
    private void recordHistory(long orderId, String from, String to, Long actor, String note) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.orderId = orderId;
        history.fromStatus = from;
        history.toStatus = to;
        history.changedByUserId = actor;
        history.note = note;
        history.changedAt = nowUtc();
        histories.save(history);
    }

    // [S4-07] Tạo dữ liệu chi tiết đơn cho màn hình xác nhận đặt hàng | Dũng
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> snapshot(long id) {
        return rawDetail(id);
    }
}
