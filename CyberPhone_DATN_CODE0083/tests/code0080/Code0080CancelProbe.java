import cyberphone.com.account.service.S2RequestAccess;
import cyberphone.com.catalog.entity.Product;
import cyberphone.com.catalog.entity.ProductVariant;
import cyberphone.com.discount.entity.Discount;
import cyberphone.com.order.entity.*;
import cyberphone.com.order.repository.OrderItemRepository;
import cyberphone.com.order.restController.S4CancelOrderRestController;
import cyberphone.com.order.service.S4CancelOrderService;
import cyberphone.com.warehouse.entity.*;
import java.lang.reflect.Proxy;
import java.util.*;
import org.springframework.web.server.ResponseStatusException;

/** Offline regression, uses the CODE0078 fake persistence context. No transaction simulation. */
public class Code0080CancelProbe {
    static final class Fixture {
        final Code0078WriterProbe.FakeEm em = new Code0078WriterProbe.FakeEm();
        final SalesOrder order = new SalesOrder();
        final Discount coupon = new Discount();
        final InventoryBalance stock = Code0078WriterProbe.balance(7, 10, 5);
        final List<OrderItem> lines = new ArrayList<>();
        final OrderItemRepository items = (OrderItemRepository) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{OrderItemRepository.class}, (proxy, method, args) -> {
                    if (method.getName().equals("findAllByOrderIdOrderByVariantIdAscIdAsc") && args[0].equals(1L))
                        return lines;
                    throw new AssertionError(method);
                });
        final S4CancelOrderService service = new S4CancelOrderService(em, items, true);
        Fixture() {
            order.setId(1L); order.setCreatedByUserId(9L); order.setChannel("ONLINE");
            order.setOrderStatus("PENDING"); order.setPaymentStatus("UNPAID"); order.setPaymentMethod("COD");
            order.setFulfillmentStatus("NOT_STARTED"); order.setCouponStatus("HELD"); order.setDiscountId(3L);
            coupon.setUsageCount(2);
            em.add(order, 1); em.add(coupon, 3); em.add(stock, 7);
            Product product = new Product();
            product.setProductType("IPHONE");
            ProductVariant variant = new ProductVariant() {
                @Override public Product getProductIdRef() { return product; }
            };
            for (long id : List.of(11L, 12L)) {
                OrderItem line = new OrderItem() {
                    @Override public ProductVariant getVariantIdRef() { return variant; }
                };
                line.setId(id); line.setVariantId(7L); line.setOrderId(1L); line.setQuantity(1);
                line.setReservationStatus("ACTIVE"); line.setAllocationStatus("NOT_ASSIGNED");
                lines.add(line);
            }
        }
        void cancel() { service.cancel(1, 9, true, "  Đổi nhu cầu  "); }
    }

    static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        System.out.println("PASS " + label);
    }
    static void rejects(Runnable call, String label) {
        try { call.run(); } catch (ResponseStatusException expected) { check(true, label); return; }
        throw new AssertionError(label);
    }
    public static void main(String[] args) {
        Fixture f = new Fixture();
        rejects(() -> new S4CancelOrderService(f.em, f.items, false).cancel(1,9,true,"x"), "flag off");
        rejects(() -> f.service.cancel(1,10,true,"x"), "foreign owner");
        rejects(() -> f.service.cancel(2,9,true,"x"), "missing order");
        rejects(() -> f.service.cancel(1,9,true," "), "blank reason");
        rejects(() -> f.service.cancel(1,9,true,"x".repeat(501)), "reason exceeds 500");
        f.cancel();
        check("CANCELLED".equals(f.order.getOrderStatus()) && f.order.getCancelledAt()!=null
                && "Đổi nhu cầu".equals(f.order.getCancelReason()), "cancelled and reason recorded");
        check(f.stock.getReserved()==3 && f.stock.getOnHand()==10, "release two units of same SKU");
        check(f.lines.stream().allMatch(line -> "RELEASED".equals(line.getReservationStatus())
                && line.getReservationReleasedAt()!=null), "both line holds released");
        check(f.coupon.getUsageCount()==1 && "RELEASED".equals(f.order.getCouponStatus()), "one voucher released");
        f.service.cancel(1,9,true,"replay");
        check(f.em.list(InventoryMovement.class).size()==2 && f.coupon.getUsageCount()==1
                && f.stock.getReserved()==3 && "Đổi nhu cầu".equals(f.order.getCancelReason()), "retry is idempotent");
        for (Object raw : f.em.list(InventoryMovement.class)) {
            InventoryMovement m = (InventoryMovement)raw;
            check(m.getPerformedBy()==9 && m.getEventKey().equals("CANCEL_RELEASE_"+m.getOrderItemId())
                    && m.getReservedDelta()==-1 && m.getOnHandDelta()==0, "audit for line "+m.getOrderItemId());
        }
        rejects(() -> f.service.cancel(1,10,true,"x"), "foreign owner on replay");
        for (String state : List.of("CONFIRMED","COMPLETED","SHIPPED")) {
            Fixture other = new Fixture();
            other.order.setOrderStatus(state);
            rejects(other::cancel, "reject "+state);
        }
        Fixture paid = new Fixture(); paid.order.setPaymentStatus("PAID"); rejects(paid::cancel, "paid");
        Fixture qr = new Fixture(); qr.order.setPaymentMethod("BANK_TRANSFER");
        qr.order.setPaymentReviewStatus("REPORTED"); rejects(qr::cancel, "bank transfer under review");
        qr.order.setPaymentReviewStatus("NOT_REPORTED"); qr.order.setDiscountId(null); qr.order.setCouponStatus("NONE");
        qr.service.cancel(1,20,false,"x".repeat(500));
        check("CANCELLED".equals(qr.order.getOrderStatus()), "staff cancel unreported transfer without coupon");
        Fixture assigned = new Fixture(); assigned.lines.get(0).setDeviceUnitId(3L);
        rejects(assigned::cancel, "allocated IMEI");
        Fixture low = new Fixture(); low.stock.setReserved(0); rejects(low::cancel, "stock underflow");
        Fixture badCoupon = new Fixture(); badCoupon.coupon.setUsageCount(0); rejects(badCoupon::cancel, "coupon underflow");
        Fixture empty = new Fixture(); empty.lines.clear(); rejects(empty::cancel, "missing lines");
        Fixture customer = new Fixture();
        List<String> required = new ArrayList<>();
        S2RequestAccess access = new S2RequestAccess(null,null) {
            @Override public long require(String header,String... roles) {
                if (!"verified".equals(header)) throw new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED);
                required.clear(); required.addAll(List.of(roles)); return 9;
            }
        };
        var controller = new S4CancelOrderRestController(access,customer.service);
        var request = new S4CancelOrderRestController.CancelRequest("Kiểm tra");
        rejects(() -> controller.cancelStaff("missing",1,request), "controller invokes access gate");
        controller.cancelSelf("verified",1,request);
        check(required.equals(List.of("CUSTOMER")), "self route role");
        controller.cancelStaff("verified",1,request);
        check(required.equals(List.of("SALES","MANAGER")), "staff route roles");
    }
}
