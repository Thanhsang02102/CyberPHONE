/**
 * Task: S4-05 | Dũng
 */
package vn.cyberphone.payment.service;


public interface SalePaymentConfirmationService {
    // [S4-05] Nút Xác nhận đã nhận tiền chuyển khoản ở chi tiết thanh toán | Dũng
    void confirmTransfer(long actor, long id, String note);

}
