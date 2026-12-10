import cyberphone.com.catalog.entity.*;
import cyberphone.com.catalog.repository.*;
import cyberphone.com.catalog.service.S2CatalogManagementService;
import cyberphone.com.catalog.service.S2CatalogManagementService.*;
import cyberphone.com.common.service.S2IdSequence;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.util.*;

/** Behavior-only probe using fake repositories; no real Hibernate / SQL Server. */
public final class S2CatalogBoundaryProbe {
 static int checks=0;
 static void check(boolean b){checks++;if(!b)throw new AssertionError("case "+checks);}
 static void reject(Runnable r){checks++;try{r.run();throw new AssertionError("missing rejection "+checks);}catch(ResponseStatusException expected){}}
 @SuppressWarnings("unchecked")
 static <T> T repository(Class<T> type,Map<Long,Object> database){
   return (T)Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,m,args)->{
      switch(m.getName()){
       case "findById" -> {return Optional.ofNullable(database.get((Long)args[0]));}
       case "saveAndFlush", "save" -> {Object entity=args[0];Long id=(Long)entity.getClass().getMethod("getId").invoke(entity);database.put(id,entity);return entity;}
       case "delete" -> {Long id=(Long)args[0].getClass().getMethod("getId").invoke(args[0]);database.remove(id);return null;}
       case "flush","deleteByVariantId" -> {return null;}
       case "saveAllAndFlush" -> {return List.of();}
      }
      throw new UnsupportedOperationException(m.getName());
   });
 }
 public static void main(String[] args){
    Map<Long,Object> c=new HashMap<>(),p=new HashMap<>(),v=new HashMap<>(),img=new HashMap<>();
    JdbcTemplate jdbc=new JdbcTemplate(){long seq=10;@Override public <T> T queryForObject(String sql,Class<T> type){return type.cast(++seq);}};
    S2CatalogManagementService svc=new S2CatalogManagementService(
       repository(CategoryRepository.class,c),repository(ProductRepository.class,p),
       repository(ProductVariantRepository.class,v),repository(ProductImageRepository.class,img),
       repository(VariantAttributeRepository.class,new HashMap<>()),new S2IdSequence(jdbc));
    reject(()->svc.createCategory(new CategoryInput("Phones","INVALID SLUG",null,"ACTIVE")));
    reject(()->svc.createCategory(new CategoryInput("  ","phones",null,"ACTIVE")));
    reject(()->svc.createCategory(new CategoryInput("Phone","phone",999L,"ACTIVE")));
    long cid=svc.createCategory(new CategoryInput("Phone","phone",null,null)).id();check(cid>0);
    reject(()->svc.updateCategory(cid,new CategoryInput(null,null,cid,null)));
    reject(()->svc.updateCategory(cid,new CategoryInput(null,null,null,"ARCHIVED")));
    check(svc.updateCategory(cid,new CategoryInput("Smartphone",null,null,"ACTIVE")).id()==cid);
    reject(()->svc.createProduct(new ProductInput(999L,"Phone","p","PHONE","Brand",null,null)));
    reject(()->svc.createProduct(new ProductInput(cid,"Phone","BAD!","PHONE","Brand",null,null)));
    long pid=svc.createProduct(new ProductInput(cid,"Phone","my-phone","PHONE","Brand",null,null)).id();check(pid>0);
    reject(()->svc.createVariant(pid,new VariantInput("SKU1","128G","BLACK",new BigDecimal("900"),new BigDecimal("1100"),null)));
    reject(()->svc.createVariant(pid,new VariantInput("SKU1","128G","BLACK",new BigDecimal("-1"),null,null)));
    long vid=svc.createVariant(pid,new VariantInput("SKU1","128G","BLACK",new BigDecimal("900"),new BigDecimal("850"),null)).id();check(vid>0);
    reject(()->svc.updateVariant(vid,new VariantInput(null,null,null,new BigDecimal("100"),null,null)));
    reject(()->svc.addImage(pid,new ImageInput(null,"http://example.com/a.png",null,null,null)));
    reject(()->svc.addImage(pid,new ImageInput(null,"https://user@example.com/a.png",null,null,null)));
    reject(()->svc.addImage(999L,new ImageInput(null,"https://example.com/a.png",null,null,null)));
    long iid=svc.addImage(pid,new ImageInput(vid,"https://example.com/a.png","Phone",0,true)).id();check(iid>0);
    reject(()->svc.updateImage(iid,new ImageInput(null,null,null,-1,null)));
    check(svc.updateImage(iid,new ImageInput(null,"https://example.com/other.jpg",null,null,null)).id()==iid);
    svc.deleteImage(iid);check(!img.containsKey(iid));
    reject(()->svc.deleteImage(iid));
    System.out.println("S2_CATALOG_OFFLINE_ASSERTIONS="+checks+" PASS");
 }
}
