package cyberphone.com.order.service;

public interface StaffOrderConfirmService {
    record Confirmation(long id, String orderCode, String orderStatus, String confirmedByUser) {}

    Confirmation confirm(long id, long actorUserId);
}
