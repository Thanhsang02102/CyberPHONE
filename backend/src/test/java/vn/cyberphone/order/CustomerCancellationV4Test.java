/**
 * Task: S6-02 | Dũng
 */
package vn.cyberphone.order;




import vn.cyberphone.account.entity.Customer;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.repository.CustomerProfileRepository;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.discount.repository.AdminDiscountRepository;
import vn.cyberphone.discount.repository.AdminDiscountVariantRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.entity.OrderDetail;
import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.CustomerCheckoutIdempotencyRepository;
import vn.cyberphone.order.repository.CustomerCheckoutMutexRepository;
import vn.cyberphone.order.repository.SaleOrderDetailRepository;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.order.repository.SaleOrderStatusHistoryRepository;
import vn.cyberphone.order.service.impl.SaleOrderServiceImpl;
import vn.cyberphone.payment.repository.SalePaymentHistoryRepository;
import vn.cyberphone.warehouse.repository.WarehouseDeviceAssignmentRepository;
import vn.cyberphone.warehouse.repository.WarehouseDeviceUnitRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

/** V4: refund-safe customer cancellation and reservation release regression tests. */
class CustomerCancellationV4Test {
    CustomerCheckoutMutexRepository checkoutMutex = mock(CustomerCheckoutMutexRepository.class);
    CustomerCheckoutIdempotencyRepository idem = mock(CustomerCheckoutIdempotencyRepository.class);
    CustomerProfileRepository customers = mock(CustomerProfileRepository.class);
    AdminUserRepository users = mock(AdminUserRepository.class);
    AdminDiscountRepository discounts = mock(AdminDiscountRepository.class);
    AdminDiscountVariantRepository discountVariants = mock(AdminDiscountVariantRepository.class);
    AdminProductVariantRepository variants = mock(AdminProductVariantRepository.class);
    SaleOrderRepository orders = mock(SaleOrderRepository.class);
    SaleOrderDetailRepository details = mock(SaleOrderDetailRepository.class);
    SaleOrderStatusHistoryRepository histories = mock(SaleOrderStatusHistoryRepository.class);
    WarehouseDeviceUnitRepository devices = mock(WarehouseDeviceUnitRepository.class);
    WarehouseDeviceAssignmentRepository assignments = mock(WarehouseDeviceAssignmentRepository.class);
    SalePaymentHistoryRepository payments = mock(SalePaymentHistoryRepository.class);
    SaleOrderServiceImpl service;
    SalesOrder order;

    // [S6-02] Xử lý thành phần dùng chung của ứng dụng | Dũng
    @BeforeEach
    void setup() {
        service = new SaleOrderServiceImpl(customers, variants, orders, details, histories, devices, assignments, payments);
        order = new SalesOrder();
        order.id = 11L;
        order.customerId = 9L;
        order.status = "PENDING";
        order.paymentStatus = "UNPAID";
        when(orders.findLockedById(11L)).thenReturn(Optional.of(order));
        User user = new User();
        user.id = 7L;
        Customer customer = new Customer();
        customer.id = 9L;
        customer.user = user;
        when(customers.findById(9L)).thenReturn(Optional.of(customer));
    }

    // [S6-02] Xử lý thành phần dùng chung của ứng dụng | Dũng
    @Test
    void cannotCancelSomeoneElsesOrder() {
        SharedApiException ex = assertThrows(SharedApiException.class, () -> service.cancelMine(11L, 8L,"Đổi quyết định mua"));
        assertEquals(HttpStatus.NOT_FOUND, ex.status());
        verify(variants, never()).releaseReservation(anyLong(), anyInt());
    }

    // [S6-02] Xử lý thành phần dùng chung của ứng dụng | Dũng
    @Test
    void cannotCancelPaidOrder() {
        order.paymentStatus = "PAID";
        SharedApiException ex = assertThrows(SharedApiException.class, () -> service.cancelMine(11L, 7L,"Đổi quyết định mua"));
        assertEquals(HttpStatus.CONFLICT, ex.status());
        verify(variants, never()).releaseReservation(anyLong(), anyInt());
    }

    // [S6-02] Xử lý thành phần dùng chung của ứng dụng | Dũng
    @Test
    void cancelPendingReleasesReservedQuantityAndWritesReason() {
        OrderDetail line = new OrderDetail();
        line.productVariantId = 25L;
        line.quantity = 2;
        line.unitPrice = BigDecimal.ONE;
        when(details.findByOrderIdOrderByIdAsc(11L)).thenReturn(List.of(line));
        when(variants.releaseReservation(25L, 2)).thenReturn(1);
        when(orders.findById(11L)).thenReturn(Optional.of(order));
        assertEquals("CANCELLED", service.cancelMine(11L, 7L,"Đặt nhầm màu điện thoại").get("status"));
        verify(variants).releaseReservation(25L, 2);
        verify(histories).save(argThat(h -> h.note.equals("Khách hủy: Đặt nhầm màu điện thoại")));
    }

    // [S6-02] Xác nhận giao đơn trừ tồn và lượng đã giữ trực tiếp, không tạo phiếu xuất | Dũng
    @Test
    void fulfillingOrderConsumesReservedQuantityDirectly() {
        order.status = "PREPARING";
        OrderDetail line = new OrderDetail();
        line.productVariantId = 25L;
        line.quantity = 2;
        line.unitPrice = BigDecimal.ONE;
        when(details.findByOrderIdOrderByIdAsc(11L)).thenReturn(List.of(line));
        when(variants.issueReserved(25L, 2)).thenReturn(1);
        when(orders.findById(11L)).thenReturn(Optional.of(order));

        assertEquals("SHIPPED", service.transition(11L, "FULFILL", null, 3L).get("status"));
        verify(variants).issueReserved(25L, 2);
        verify(details, times(2)).findByOrderIdOrderByIdAsc(11L);
    }
}
