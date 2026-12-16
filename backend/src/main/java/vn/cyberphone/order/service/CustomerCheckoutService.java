/**
 * Task: S3-03 | Dũng
 */
package vn.cyberphone.order.service;




import vn.cyberphone.order.dto.OrderDtos.CheckoutRequest;
import vn.cyberphone.order.dto.OrderDtos;
import java.util.Map;
public interface CustomerCheckoutService {
    // [S3-03] Nút Đặt hàng COD/QR trong trang Checkout | Dũng
    Map<String, Object> checkout(OrderDtos.CheckoutRequest request, String idempotencyKey, Long userId);
}
