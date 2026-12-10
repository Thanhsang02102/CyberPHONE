import cyberphone.com.catalog.entity.*;
import cyberphone.com.common.service.S2IdSequence;
import cyberphone.com.order.entity.*;
import cyberphone.com.order.service.S3PosOrderService;
import cyberphone.com.payment.entity.PaymentTransaction;
import cyberphone.com.warehouse.entity.*;
import cyberphone.com.warehouse.service.*;
import jakarta.persistence.*;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

/** Offline fake-EntityManager probe: tests decisions ONLY; no transaction rollback/SQL proof. */
public class Code0078WriterProbe {
    static int n=0;
    static void ok(boolean yes,String what){if(!yes)throw new AssertionError(what);System.out.println("PASS "+(++n)+" "+what);}
    static void reject(Runnable action,String what){try{action.run();throw new AssertionError("accepted: "+what);}catch(ResponseStatusException x){ok(true,what);}}
    static class FakeJdbc extends JdbcTemplate {
        long id=900;
        @SuppressWarnings("unchecked") public <T> T queryForObject(String sql,Class<T> type){return (T) Long.valueOf(++id);}
    }
    static class FakeEm implements EntityManager {
        Map<Class<?>,Map<Long,Object>> db=new HashMap<>();long generated=5000;
        void add(Object obj,long id){db.computeIfAbsent(obj.getClass(),k->new LinkedHashMap<>()).put(id,obj);}
        @SuppressWarnings("unchecked") List<Object> list(Class<?> klass) {return new ArrayList<>(db.getOrDefault(klass,Map.of()).values());}
        @Override public boolean isJoinedToTransaction(){return true;}
        @Override public <T>T find(Class<T> t,Object id,LockModeType m){return t.cast(db.getOrDefault(t,Map.of()).get(((Number)id).longValue()));}
        @Override public void persist(Object obj){
            if(obj instanceof InventoryBalance balance) {add(obj,balance.getVariantId());return;}
            try {
                Method getter=obj.getClass().getMethod("getId");
                Object id=getter.invoke(obj);
                if(id==null) {id=++generated;obj.getClass().getMethod("setId",Long.class).invoke(obj,id);}
                add(obj,((Number)id).longValue());
            }catch(ReflectiveOperationException e){throw new RuntimeException(e);}
        }
        @Override public void remove(Object obj){db.getOrDefault(obj.getClass(),Map.of()).values().remove(obj);}
        @Override public void flush(){}
        @Override public <T> TypedQuery<T> createQuery(String q,Class<T> c){return new FQuery<>(this,q,c);}
    }
    static class FQuery<T> implements TypedQuery<T> {
        FakeEm em;String sql;Class<T> type;Map<String,Object> args=new HashMap<>();int max=999;
        FQuery(FakeEm em,String sql,Class<T> type){this.em=em;this.sql=sql;this.type=type;}
        public TypedQuery<T> setParameter(String name,Object v){args.put(name,v);return this;}
        public TypedQuery<T> setMaxResults(int value){max=value;return this;}
        @SuppressWarnings("unchecked") public List<T> getResultList(){
            List<Object> result=new ArrayList<>();
            if(sql.startsWith("select i from StockReceiptItem"))for(Object o:em.list(StockReceiptItem.class))
                {StockReceiptItem item=(StockReceiptItem)o;if(item.getReceiptId().equals(args.get("id")))result.add(o);}
            else if(sql.startsWith("select l from StockReceiptDevice"))for(Object o:em.list(StockReceiptDevice.class))
                {StockReceiptDevice l=(StockReceiptDevice)o;if(l.getReceiptItemId().equals(args.get("id")))result.add(o);}
            else if(sql.startsWith("select o.id from OrderItem"))for(Object o:em.list(OrderItem.class))
                {OrderItem item=(OrderItem)o;if(item.getDeviceUnitId()!=null&&item.getDeviceUnitId().equals(args.get("id")))result.add(item.getId());}
            else if(sql.startsWith("select i.id from OrderItem"))for(Object o:em.list(OrderItem.class))
                {OrderItem item=(OrderItem)o;if(item.getDeviceUnitId()!=null&&item.getDeviceUnitId().equals(args.get("deviceId")))result.add(item.getId());}
            else if(sql.startsWith("select d.id from DeviceUnit"))for(Object o:em.list(DeviceUnit.class))
                {DeviceUnit d=(DeviceUnit)o;if(d.getImei().equals(args.get("imei")))result.add(d.getId());}
            else if(sql.startsWith("select o from SalesOrder"))for(Object o:em.list(SalesOrder.class))
                {SalesOrder ord=(SalesOrder)o;if(Objects.equals(ord.getRequestKey(),args.get("key")))result.add(ord);}
            else throw new IllegalStateException("unsupported fake query: "+sql);
            result.sort(Comparator.comparing(x->x instanceof StockReceiptItem i?i.getId():x instanceof StockReceiptDevice l?l.getId():0L));
            return result.stream().limit(max).map(x->(T)x).toList();
        }
    }
    static InventoryBalance balance(long sku,int onHand,int reserved){
        try{
            Constructor<InventoryBalance> c=InventoryBalance.class.getDeclaredConstructor();c.setAccessible(true);
            InventoryBalance b=c.newInstance();b.setVariantId(sku);b.setOnHand(onHand);b.setReserved(reserved);b.setVersion(1);return b;
        }catch(Exception e){throw new RuntimeException(e);}
    }
    static DeviceUnit device(long id,long sku,String imei,String status){DeviceUnit d=new DeviceUnit();d.setId(id);d.setVariantId(sku);d.setImei(imei);d.setConditionStatus("NEW");d.setStatus(status);return d;}
    static Product product(long id){Product p=new Product();p.setId(id);p.setProductType("IPHONE");p.setStatus("ACTIVE");p.setName("Test phone");return p;}
    static ProductVariant variant(long id,long product){ProductVariant v=new ProductVariant();v.setId(id);v.setProductId(product);v.setStatus("ACTIVE");v.setSkuCode("SKU-1");v.setVariantName("128GB");v.setPrice(new BigDecimal("1000.00"));return v;}
    public static void main(String[] args){
        S3InventoryWritePolicy.balance(5,2,-3);ok(true,"stock preserves reserved amount");
        reject(()->S3InventoryWritePolicy.balance(5,2,-4),"cannot consume reserved stock");
        reject(()->S3InventoryWritePolicy.balance(1,2,0),"cannot accept invalid balance");
        reject(()->S3InventoryWritePolicy.balance(Integer.MAX_VALUE,0,1),"cannot overflow stock");
        S3InventoryWritePolicy.imeis(List.of("123456789012345","123456789012346"),2);ok(true,"two distinct IMEI");
        reject(()->S3InventoryWritePolicy.imeis(List.of("123456789012345","123456789012345"),2),"reject duplicate IMEI");
        reject(()->S3InventoryWritePolicy.imeis(List.of("12345678901234"),1),"reject non-15-digit IMEI");
        reject(()->S3InventoryWritePolicy.imeis(List.of("123456789012345"),2),"reject incomplete IMEI set");
        reject(()->S3InventoryWritePolicy.reason("too short"),"void must have audit reason");
        reject(()->S3InventoryWritePolicy.enabled(false),"stock transition default-off");
        FakeEm em=new FakeEm();S2IdSequence keys=new S2IdSequence(new FakeJdbc());
        S3WarehouseTransitionService disabled=new S3WarehouseTransitionService(em,keys,false);
        reject(()->disabled.confirm(1,100),"service denied by default flag");
        S3WarehouseTransitionService warehouse=new S3WarehouseTransitionService(em,keys,true);
        em.add(product(1),1);em.add(variant(10,1),10);em.add(balance(10,0,0),10);
        StockReceipt rec=new StockReceipt();rec.setId(100L);rec.setStatus("DRAFT");em.add(rec,100);
        StockReceiptItem item=new StockReceiptItem();item.setId(101L);item.setReceiptId(100L);item.setVariantId(10L);item.setQuantity(2);em.add(item,101);
        var input=new S3WarehouseTransitionService.ImeiInput(List.of("123456789012345","123456789012346"));
        ok(warehouse.bindImeis(7,100,101,input).affected()==2,"bind 2 staged IMEIs");
        ok(warehouse.bindImeis(7,100,101,input).affected()==2,"same PUT is idempotent");
        reject(()->warehouse.bindImeis(7,100,101,new S3WarehouseTransitionService.ImeiInput(List.of("123456789012345","123456789012345"))),"duplicate PUT refused");
        ok(warehouse.confirm(7,100).affected()==2,"receipt confirm transaction candidate");
        ok(em.find(InventoryBalance.class,10L).getOnHand()==2,"confirmed stock increment");
        ok(em.list(DeviceUnit.class).stream().allMatch(x->"IN_STOCK".equals(((DeviceUnit)x).getStatus())),"confirmed devices available");
        reject(()->warehouse.confirm(7,100),"second confirm blocked");
        reject(()->warehouse.voidConfirmed(7,100,new S3WarehouseTransitionService.VoidInput("short")),"reject void without reason");
        var reason=new S3WarehouseTransitionService.VoidInput("Inventory entry reversed");
        ok(warehouse.voidConfirmed(7,100,reason).affected()==2,"void confirmed receipt");
        ok(em.find(InventoryBalance.class,10L).getOnHand()==0,"void reversed stock");
        reject(()->warehouse.voidConfirmed(7,100,reason),"second void refused");
        StockReceipt rec2=new StockReceipt();rec2.setId(200L);rec2.setStatus("DRAFT");em.add(rec2,200);
        StockReceiptItem line2=new StockReceiptItem();line2.setId(201L);line2.setReceiptId(200L);line2.setVariantId(10L);line2.setQuantity(1);em.add(line2,201);
        warehouse.bindImeis(7,200,201,new S3WarehouseTransitionService.ImeiInput(List.of("123456789012347")));
        ok(warehouse.bindImeis(7,200,201,new S3WarehouseTransitionService.ImeiInput(List.of())).affected()==0,"clear staged IMEI set");
        ok(em.list(StockReceiptDevice.class).stream().noneMatch(x->((StockReceiptDevice)x).getReceiptItemId()==201L),"clear removes staged link");
        DeviceUnit assignDevice=device(300,10,"123456789012349","IN_STOCK");em.add(assignDevice,300);
        InventoryBalance stock=em.find(InventoryBalance.class,10L);stock.setOnHand(1);stock.setReserved(1);
        SalesOrder order=new SalesOrder();order.setId(400L);order.setOrderStatus("CONFIRMED");em.add(order,400);
        OrderItem orderLine=new OrderItem();orderLine.setId(401L);orderLine.setOrderId(400L);orderLine.setVariantId(10L);
        orderLine.setQuantity(1);orderLine.setReservationStatus("ACTIVE");orderLine.setAllocationStatus("NOT_ASSIGNED");em.add(orderLine,401);
        var assign=new S3WarehouseTransitionService.AssignInput(List.of(new S3WarehouseTransitionService.Assignment(401,300)));
        ok(warehouse.assignImeis(7,400,assign).affected()==1,"assign one reserved phone IMEI");
        ok(stock.getOnHand()==1 && stock.getReserved()==1,"assignment does not alter stock counts");
        ok(warehouse.assignImeis(7,400,assign).affected()==0,"IMEI assign idempotent replay");
        reject(()->warehouse.voidConfirmed(7,200,reason),"cannot void draft receipt");
        Product accessory=product(2);accessory.setProductType("ACCESSORY");em.add(accessory,2);
        em.add(variant(11,2),11);
        StockReceipt rec3=new StockReceipt();rec3.setId(600L);rec3.setStatus("DRAFT");em.add(rec3,600);
        StockReceiptItem accessoryLine=new StockReceiptItem();accessoryLine.setId(601L);
        accessoryLine.setReceiptId(600L);accessoryLine.setVariantId(11L);accessoryLine.setQuantity(4);em.add(accessoryLine,601);
        ok(em.find(InventoryBalance.class,11L)==null,"new SKU initially has no balance row");
        ok(warehouse.confirm(7,600).affected()==4,"first receipt for accessory SKU confirms without IMEI");
        ok(em.find(InventoryBalance.class,11L).getOnHand()==4,"first receipt initializes SKU balance atomically in source");
        ok(warehouse.voidConfirmed(7,600,reason).affected()==4,"void accessory receipt without IMEIs");
        ok(em.find(InventoryBalance.class,11L).getOnHand()==0,"void accessory restores zero balance");
        S3PosOrderService off=new S3PosOrderService(em,keys,false);
        var posInput=new S3PosOrderService.PosInput("AABBCCDDEEFF1122","Walk-in",
                List.of(new S3PosOrderService.PosLine(10L,1,List.of(300L))),new BigDecimal("1000.00"),true);
        reject(()->off.create(7,posInput),"POS default-off");
        // Separate, never-assigned device for POS.
        DeviceUnit posUnit=device(500,10,"123456789012359","IN_STOCK");em.add(posUnit,500);
        stock.setOnHand(2);stock.setReserved(1);
        var pos=new S3PosOrderService(em,keys,true);
        var cash=new S3PosOrderService.PosInput("AABBCCDDEEFF1122","Walk-in",
                List.of(new S3PosOrderService.PosLine(10L,1,List.of(500L))),new BigDecimal("1000.00"),true);
        var sale=pos.create(7,cash);
        ok(sale.id()>0 && !sale.replayed(),"POS creates cash-only order");
        ok(stock.getOnHand()==1 && stock.getReserved()==1,"POS consumes only unreserved stock");
        ok("SOLD".equals(posUnit.getStatus()),"POS marks device SOLD");
        ok(em.list(PaymentTransaction.class).size()==1,"POS records cash receipt ledger");
        ok(pos.create(7,cash).replayed(),"POS idempotent exact replay");
        reject(()->pos.create(7,new S3PosOrderService.PosInput("AABBCCDDEEFF1122","Walk-in",
                cash.lines(),new BigDecimal("1001.00"),true)),"POS same key changed cash rejected");
        reject(()->pos.create(7,new S3PosOrderService.PosInput("1234567890123456","Walk-in",
                cash.lines(),new BigDecimal("999.00"),true)),"POS insufficient cash rejected");
        System.out.println("PASS_TOTAL="+n+" FAKE_JPA_ONLY; NO_SQL_NO_HTTP_NO_ROLLBACK_PROOF");
    }
}
