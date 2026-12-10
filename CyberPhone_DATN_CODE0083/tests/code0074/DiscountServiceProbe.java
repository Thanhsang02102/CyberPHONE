import cyberphone.com.common.service.S2IdSequence;
import cyberphone.com.discount.entity.Discount;
import cyberphone.com.discount.repository.DiscountRepository;
import cyberphone.com.discount.service.DiscountFormPolicy;
import cyberphone.com.discount.service.S3DiscountService;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

/** Repository-stub service behavior; does NOT imply Hibernate/SQL integration. */
public final class DiscountServiceProbe {
 static int checks=0;
 static void ok(boolean b){checks++;if(!b)throw new AssertionError("failed check "+checks);}
 static void reject(Runnable test){checks++;try{test.run();throw new AssertionError("unexpected success");}catch(ResponseStatusException expected){}}
 static DiscountFormPolicy.Input form(String code, String status) {
  LocalDateTime now=LocalDateTime.now(ZoneOffset.UTC);
  return new DiscountFormPolicy.Input(code,"Demo Discount","PERCENT",new BigDecimal("20.00"),
     new BigDecimal("50000.00"),BigDecimal.ZERO,5,now.minusDays(1),now.plusDays(10),status);
 }
 public static void main(String[] args){
  Map<Long,Discount> store=new HashMap<>();
  DiscountRepository repo=(DiscountRepository)Proxy.newProxyInstance(DiscountRepository.class.getClassLoader(),
      new Class<?>[]{DiscountRepository.class},(proxy,method,argv)->switch(method.getName()){
      case "findByCode" -> store.values().stream().filter(d->d.getCode().equals(argv[0])).findFirst();
      case "findById" -> Optional.ofNullable(store.get((Long)argv[0]));
      case "saveAndFlush" -> { Discount d=(Discount)argv[0]; store.put(d.getId(),d);yield d; }
      default -> throw new AssertionError("unexpected repository method: "+method.getName());
  });
  JdbcTemplate fakeIds=new JdbcTemplate(){ @Override public <T> T queryForObject(String sql,Class<T> type){
      if(!sql.equals("SELECT NEXT VALUE FOR dbo.Seq_Discount_Id"))throw new AssertionError("nonfixed sequence");
      return type.cast(77L);
  }};
  S3DiscountService service=new S3DiscountService(repo,new S2IdSequence(fakeIds));
  var created=service.create(form("SAVE20","ACTIVE"));
  ok(created.id()==77L);ok(created.usageCount()==0);ok(created.code().equals("SAVE20"));ok(created.status().equals("ACTIVE"));
  reject(()->service.create(form("SAVE20","ACTIVE")));
  var check=service.validate("SAVE20",new BigDecimal("100.00"));
  ok(check.reduction().compareTo(new BigDecimal("20.00"))==0);
  ok(check.payable().compareTo(new BigDecimal("80.00"))==0);
  reject(()->service.validate("invalid lower",new BigDecimal("100.00")));
  reject(()->service.validate("UNKNOWN",new BigDecimal("100.00")));
  var patch=new DiscountFormPolicy.Input(null,null,null,null,null,null,null,null,null,"INACTIVE");
  var updated=service.update(77,patch);ok(updated.status().equals("INACTIVE"));ok(updated.code().equals("SAVE20"));
  reject(()->service.validate("SAVE20",new BigDecimal("100.00")));
  var renamed=new DiscountFormPolicy.Input("NEWCODE",null,null,null,null,null,null,null,null,null);
  reject(()->service.update(77,renamed));
  store.get(77L).setUsageCount(4);
  var capTooSmall=new DiscountFormPolicy.Input(null,null,null,null,null,null,3,null,null,null);
  reject(()->service.update(77,capTooSmall));
  reject(()->service.update(-1,patch));
  reject(()->service.update(2,patch));
  reject(()->service.list(-1,20));
  reject(()->service.list(0,500));
  System.out.println("CODE0074_DISCOUNT_SERVICE_FAKE_REPOSITORY_CHECKS="+checks+" PASS");
 }
}
