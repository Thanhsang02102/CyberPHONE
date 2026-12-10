import cyberphone.com.common.service.S2IdSequence;
import cyberphone.com.warehouse.entity.*;
import cyberphone.com.warehouse.repository.*;
import cyberphone.com.catalog.repository.ProductVariantRepository;
import cyberphone.com.warehouse.service.S3WarehouseDraftService;
import cyberphone.com.warehouse.service.S3WarehouseDraftService.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/** Offline fake-repo boundary checks. DOES NOT test JPA/SQL/Spring transactions. */
public class S3WarehouseDraftProbe {
 static int passed=0;
 static final Map<Long,Supplier> suppliersDb=new HashMap<>();
 static final Map<Long,StockReceipt> receiptsDb=new HashMap<>();
 static final Map<Long,StockReceiptItem> itemsDb=new HashMap<>();
 static boolean linksPresent=false;
 static <T> T proxy(Class<T> type,java.lang.reflect.InvocationHandler action){return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class[]{type},action));}
 static void check(boolean good){if(!good)throw new AssertionError("failed #"+(passed+1));passed++;}
 static void rejected(Runnable r){try{r.run();throw new AssertionError("unexpected acceptance #"+(passed+1));}catch(ResponseStatusException correct){passed++;}}
 public static void main(String[] args){
  AtomicLong ids=new AtomicLong(100);
  S2IdSequence gen=new S2IdSequence(new JdbcTemplate(){@SuppressWarnings("unchecked")
   @Override public <T> T queryForObject(String sql,Class<T> type){if(!sql.startsWith("SELECT NEXT VALUE FOR dbo.Seq_"))throw new AssertionError(sql);return (T) Long.valueOf(ids.incrementAndGet());}});
  SupplierRepository suppliers=proxy(SupplierRepository.class,(p,m,a)->switch(m.getName()){
   case "existsBySupplierCode" -> suppliersDb.values().stream().anyMatch(s->s.getSupplierCode().equals(a[0]));
   case "saveAndFlush" -> {Supplier s=(Supplier)a[0];suppliersDb.put(s.getId(),s);yield s;}
   case "findById" -> Optional.ofNullable(suppliersDb.get((Long)a[0]));
   default -> throw new UnsupportedOperationException(m.getName());
  });
  StockReceiptRepository receipts=proxy(StockReceiptRepository.class,(p,m,a)->switch(m.getName()){
   case "saveAndFlush", "save" -> {StockReceipt s=(StockReceipt)a[0];receiptsDb.put(s.getId(),s);yield s;}
   case "findTopById" -> Optional.ofNullable(receiptsDb.get((Long)a[0]));
   default -> throw new UnsupportedOperationException(m.getName());
  });
  StockReceiptItemRepository items=proxy(StockReceiptItemRepository.class,(p,m,a)->switch(m.getName()){
   case "findByReceiptIdOrderByIdAsc" -> itemsDb.values().stream().filter(x->x.getReceiptId().equals(a[0])).sorted(Comparator.comparing(StockReceiptItem::getId)).toList();
   case "deleteAllInBatch" -> {for(Object x:(Iterable<?>)a[0])itemsDb.remove(((StockReceiptItem)x).getId());yield null;}
   case "save" -> {StockReceiptItem i=(StockReceiptItem)a[0];itemsDb.put(i.getId(),i);yield i;}
   case "flush" -> null;
   default -> throw new UnsupportedOperationException(m.getName());
  });
  StockReceiptDeviceRepository links=proxy(StockReceiptDeviceRepository.class,(p,m,a)->switch(m.getName()){
   case "findByReceiptItemIdIn" -> linksPresent?java.util.Collections.singletonList((StockReceiptDevice)null):List.of();
   default -> throw new UnsupportedOperationException(m.getName());
  });
  ProductVariantRepository variants=proxy(ProductVariantRepository.class,(p,m,a)->switch(m.getName()){
   case "existsById" -> ((Long)a[0])==42L||((Long)a[0])==43L;
   default -> throw new UnsupportedOperationException(m.getName());
  });
  S3WarehouseDraftService blocked=new S3WarehouseDraftService(suppliers,receipts,items,links,variants,gen,false);
  rejected(()->blocked.createSupplier(new SupplierInput("SP01","Test",null,null,null)));
  rejected(()->blocked.createReceipt(1,new ReceiptInput(1L,null)));
  rejected(()->blocked.cancelDraft(1));
  rejected(()->blocked.replaceItems(1,List.of(new ItemInput(42L,1,BigDecimal.ONE))));
  S3WarehouseDraftService s=new S3WarehouseDraftService(suppliers,receipts,items,links,variants,gen,true);
  rejected(()->s.createSupplier(null));
  rejected(()->s.createSupplier(new SupplierInput("bad space","Test",null,null,null)));
  SupplierData supplier=s.createSupplier(new SupplierInput("SP01","Test Store","123",null,null));
  check(supplier.id()>100&&"ACTIVE".equals(supplier.status()));
  rejected(()->s.createSupplier(new SupplierInput("SP01","Duplicate",null,null,null)));
  rejected(()->s.createReceipt(1,new ReceiptInput(999L,"missing")));
  rejected(()->s.createReceipt(0,new ReceiptInput(supplier.id(),null)));
  DraftData d=s.createReceipt(22,new ReceiptInput(supplier.id(),"new"));
  check("DRAFT".equals(d.status())&&receiptsDb.get(d.id()).getCreatedBy()==22L);
  rejected(()->s.replaceItems(d.id(),List.of()));
  rejected(()->s.replaceItems(d.id(),List.of(new ItemInput(999L,1,BigDecimal.ONE))));
  rejected(()->s.replaceItems(d.id(),List.of(new ItemInput(42L,0,BigDecimal.ONE))));
  rejected(()->s.replaceItems(d.id(),List.of(new ItemInput(42L,1,new BigDecimal("1.234")))));
  rejected(()->s.replaceItems(d.id(),List.of(new ItemInput(42L,1,BigDecimal.ONE),new ItemInput(42L,2,BigDecimal.ONE))));
  DraftData replaced=s.replaceItems(d.id(),List.of(new ItemInput(42L,2,new BigDecimal("100.00")),new ItemInput(43L,1,BigDecimal.ONE)));
  check("DRAFT".equals(replaced.status())&&itemsDb.size()==2);
  linksPresent=true;
  rejected(()->s.replaceItems(d.id(),List.of(new ItemInput(42L,1,BigDecimal.ONE))));
  check(itemsDb.size()==2);
  rejected(()->s.cancelDraft(d.id()));
  linksPresent=false;
  DraftData cancelled=s.cancelDraft(d.id());
  check("CANCELLED".equals(cancelled.status()));
  rejected(()->s.cancelDraft(d.id()));
  rejected(()->s.replaceItems(d.id(),List.of(new ItemInput(42L,1,BigDecimal.ONE))));
  System.out.println("CODE0077_DRAFT_FAKE_REPO_ASSERTIONS="+passed+" PASS (NO SQL/JPA TX)");
 }
}
