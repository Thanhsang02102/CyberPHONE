import cyberphone.com.account.service.S2RequestAccess;
import cyberphone.com.order.entity.OrderItem;
import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.order.repository.OrderItemRepository;
import cyberphone.com.order.repository.SalesOrderRepository;
import cyberphone.com.order.restController.S4SelfOrderReadRestController;
import cyberphone.com.order.service.S4CancelOrderService;
import cyberphone.com.order.service.S4SelfOrderReadService;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

/** Tests controller, DTOs and arguments to derived Spring Data methods, without a database. */
public class Code0081ReadProbe {
    static final long OWNER = 12L;
    static final long ORDER = 9007199254740993L;
    static int lineReads;
    static <T> T proxy(Class<T> type, InvocationHandler calls) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},calls));
    }
    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name);
    }
    static void rejected(Runnable call, String name) {
        try { call.run(); } catch (ResponseStatusException expected) { check(true,name); return; }
        throw new AssertionError(name);
    }
    public static void main(String[] args) {
        SalesOrder order = new SalesOrder();
        order.setId(ORDER); order.setCreatedByUserId(OWNER); order.setOrderCode("CP-123");
        order.setChannel("ONLINE"); order.setOrderStatus("PENDING"); order.setPaymentStatus("UNPAID");
        order.setPaymentMethod("COD"); order.setFulfillmentStatus("NOT_STARTED"); order.setGrandTotal(BigDecimal.TEN);
        OrderItem line = new OrderItem();
        line.setId(100L); line.setQuantity(2); line.setSkuCodeSnapshot("old-SKU");
        line.setProductNameSnapshot("Tên lúc mua"); line.setUnitSellingPrice(BigDecimal.ONE);
        SalesOrderRepository orders = proxy(SalesOrderRepository.class, (obj,m,a) -> {
            if (m.getName().equals("findByIdAndCreatedByUserIdAndChannel")) {
                return a[0].equals(ORDER) && a[1].equals(OWNER) && a[2].equals("ONLINE") ? Optional.of(order) : Optional.empty();
            }
            if (m.getName().equals("findByCreatedByUserIdAndChannel")) {
                var req = (PageRequest)a[2];
                check(a[1].equals("ONLINE") && req.getSort().direction()==Sort.Direction.DESC
                        && req.getSort().property().equals("id"), "list channel and sort");
                boolean owns = a[0].equals(OWNER);
                return proxy(Page.class, (p,fn,args2) -> switch(fn.getName()) {
                    case "getContent" -> owns && req.getPageNumber()==0 ? List.of(order) : List.of();
                    case "getTotalElements" -> owns ? 1L : 0L;
                    default -> throw new AssertionError(fn);
                });
            }
            throw new AssertionError("Unexpected unscoped query " + m);
        });
        var items = proxy(OrderItemRepository.class,(obj,m,a) -> {
            if (!m.getName().equals("findAllByOrderIdOrderByVariantIdAscIdAsc") || !a[0].equals(ORDER))
                throw new AssertionError(m);
            lineReads++; return List.of(line);
        });
        var access = new S2RequestAccess(null,null) {
            @Override public long require(String token,String...roles) {
                if (!Arrays.equals(roles,new String[]{"CUSTOMER"})) throw new AssertionError("role");
                if ("other".equals(token)) return 99L;
                if (!"self".equals(token)) throw new ResponseStatusException(FORBIDDEN);
                return OWNER;
            }
        };
        var service = new S4SelfOrderReadService(orders,items,new S4CancelOrderService(null,null,true));
        var api = new S4SelfOrderReadRestController(access,service);
        var first = api.list("self",0,1).data();
        check(first.size()==1 && first.page()==0 && first.content().get(0).id().equals(Long.toString(ORDER)), "page and exact BIGINT ID");
        check(api.list("other",0,1).data().totalElements()==0, "foreign list empty");
        var empty = api.list("self",1,1).data();
        check(empty.content().isEmpty() && empty.totalElements()==1, "empty page retains total");
        rejected(()->api.list("bad",0,20), "list requires customer");
        rejected(()->api.detail("bad",ORDER), "detail requires customer");
        rejected(()->api.detail("other",ORDER), "foreign order");
        rejected(()->api.detail("self",42), "unknown order");
        rejected(()->api.detail("self",0), "invalid order ID");
        rejected(()->api.list("self",-1,20), "negative page");
        rejected(()->api.list("self",100001,20), "page above limit");
        rejected(()->api.list("self",0,0), "zero size");
        rejected(()->api.list("self",0,51), "size above limit");
        check(lineReads==0, "no line lookup before authorized detail");
        var detail = api.detail("self",ORDER).data();
        check(detail.items().get(0).sku().equals("old-SKU") && detail.items().get(0).productName().equals("Tên lúc mua")
                && detail.items().get(0).unitPrice().equals(BigDecimal.ONE), "stored line snapshots");
        check(detail.canRequestCancellation(), "eligible order with writer enabled");
        var disabled = new S4SelfOrderReadService(orders,items,new S4CancelOrderService(null,null,false));
        check(!disabled.detail(OWNER,ORDER).canRequestCancellation(),"read allowed with writer disabled");
        order.setOrderStatus("CANCELLED"); order.setCancelReason("Đổi ý");
        var cancelled = service.detail(OWNER,ORDER);
        check(!cancelled.canRequestCancellation() && cancelled.cancelReason().equals("Đổi ý"), "cancelled detail and reason");
    }
}
