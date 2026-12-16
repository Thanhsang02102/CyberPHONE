/**
 * Task: S6-02 | Dũng
 */
package vn.cyberphone.order;




import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.repository.CustomerProfileRepository;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.discount.repository.AdminDiscountRepository;
import vn.cyberphone.discount.repository.AdminDiscountVariantRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.dto.OrderDtos.CartLine;
import vn.cyberphone.order.dto.OrderDtos.CheckoutRequest;
import vn.cyberphone.order.dto.OrderDtos;
import vn.cyberphone.order.repository.CustomerCheckoutIdempotencyRepository;
import vn.cyberphone.order.repository.CustomerCheckoutMutexRepository;
import vn.cyberphone.order.repository.SaleOrderDetailRepository;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.order.repository.SaleOrderStatusHistoryRepository;
import vn.cyberphone.order.service.SaleOrderService;
import vn.cyberphone.order.service.impl.CustomerCheckoutServiceImpl;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class OrderValidationTest {

    // [S6-02] Xử lý chức năng service của OrderValidationTest | Dũng
    private CustomerCheckoutServiceImpl service() {
        return new CustomerCheckoutServiceImpl(
            mock(CustomerCheckoutMutexRepository.class), mock(CustomerCheckoutIdempotencyRepository.class),
            mock(CustomerProfileRepository.class), mock(AdminUserRepository.class),
            mock(AdminDiscountRepository.class), mock(AdminDiscountVariantRepository.class),
            mock(AdminProductVariantRepository.class), mock(SaleOrderRepository.class),
            mock(SaleOrderDetailRepository.class), mock(SaleOrderStatusHistoryRepository.class),
            mock(vn.cyberphone.order.service.SaleOrderService.class),
            java.util.Base64.getEncoder().encodeToString(new byte[32]));
    }

    // [S6-02] Xử lý chức năng request của OrderValidationTest | Dũng
    private OrderDtos.CheckoutRequest request(String fulfillment, String address, String method) {
        return new OrderDtos.CheckoutRequest("Nguyễn Văn A","0912345678", address,
        fulfillment, method, null, List.of(new OrderDtos.CartLine(1L, 1)));
    }
    // [S6-02] Xử lý thành phần dùng chung của ứng dụng | Dũng
    @Test void rejectsMissingIdempotencyKeyBeforeWritingToDatabase() {
        assertThrows(SharedApiException.class, () -> service().checkout(
        request("DELIVERY","Hà Nội","COD"), null, 1L));
    }
    // [S6-02] Xử lý thành phần dùng chung của ứng dụng | Dũng
    @Test void rejectsDeliveryWithoutAddress() {
        assertThrows(SharedApiException.class, () -> service().checkout(
        request("DELIVERY", null,"COD"),"0123456789abcdef", 1L));
    }
    // [S6-02] Xử lý thành phần dùng chung của ứng dụng | Dũng
    @Test void rejectsUnsupportedPaymentMethod() {
        assertThrows(SharedApiException.class, () -> service().checkout(
        request("PICKUP", null,"CARD"),"0123456789abcdef", 1L));
    }
    // [S6-02] Xử lý thành phần dùng chung của ứng dụng | Dũng
    @Test void rejectsEmptyCart() {
        var r = new OrderDtos.CheckoutRequest("A","0912345678", null,"PICKUP","COD", null, List.of());
        assertThrows(SharedApiException.class, () -> service().checkout(r,"0123456789abcdef", 1L));
    }
    // [S6-02] Xử lý thành phần dùng chung của ứng dụng | Dũng
    @Test void fingerprintIsStableForSameText() {
        assertEquals(CustomerCheckoutServiceImpl.sha256("s3-checkout"), CustomerCheckoutServiceImpl.sha256("s3-checkout"));
        assertNotEquals(CustomerCheckoutServiceImpl.sha256("a"), CustomerCheckoutServiceImpl.sha256("b"));
    }
}
