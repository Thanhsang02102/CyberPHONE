import cyberphone.com.discount.service.DiscountFormPolicy;
import cyberphone.com.discount.service.DiscountQuoteEvaluationPolicy;
import cyberphone.com.order.dto.CheckoutCouponSnapshot;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Offline JDK21 executable tests. This is NOT a real JUnit/SQL HTTP test. */
public class DiscountPolicyProbe {
    static int count=0;
    static void ok(boolean x,String reason){count++;if(!x)throw new AssertionError(reason);}
    static void rejected(Runnable action,String reason){count++;try{action.run();throw new AssertionError("accepted: "+reason);}catch(IllegalArgumentException|IllegalStateException good){}}
    static DiscountFormPolicy.Input form(String code,String type,String value,String status){
        return new DiscountFormPolicy.Input(code,"Student discount",type,new BigDecimal(value),null,
            BigDecimal.ZERO,20,LocalDateTime.of(2026,11,1,0,0),LocalDateTime.of(2026,12,1,0,0),status);
    }
    static CheckoutCouponSnapshot coupon(String status,int used,Integer limit) {
        return new CheckoutCouponSnapshot(7,"SAVE20",status,"PERCENT",new BigDecimal("20.00"),
            new BigDecimal("30.00"),new BigDecimal("10.00"),limit,used,1,
            LocalDateTime.of(2026,11,1,0,0),LocalDateTime.of(2026,12,1,0,0));
    }
    public static void main(String[] args) {
        DiscountFormPolicy.validate(form("SAVE20","PERCENT","20.00","ACTIVE"));ok(true,"valid form");
        DiscountFormPolicy.validate(form("FIXED","AMOUNT","1000.00","INACTIVE"));ok(true,"valid amount");
        rejected(()->DiscountFormPolicy.validate(form("lowcode","PERCENT","20.00","ACTIVE")),"lowercase code");
        rejected(()->DiscountFormPolicy.validate(form("SAVE20","PERCENT","101.00","ACTIVE")),"over 100");
        rejected(()->DiscountFormPolicy.validate(form("SAVE20","AMOUNT","0.00","ACTIVE")),"zero amount");
        rejected(()->DiscountFormPolicy.validate(form("SAVE20","AMOUNT","1.123","ACTIVE")),"subcent amount");
        rejected(()->DiscountFormPolicy.validate(form("SAVE20","AMOUNT","-1.00","ACTIVE")),"negative");
        rejected(()->DiscountFormPolicy.validate(form("SAVE20","AMOUNT","5.00","CANCELLED")),"status");
        rejected(()->DiscountFormPolicy.validate(new DiscountFormPolicy.Input("SAVE20","", "AMOUNT",new BigDecimal("5.00"),null,BigDecimal.ZERO,
                10,LocalDateTime.of(2026,11,1,0,0),LocalDateTime.of(2026,12,1,0,0),"ACTIVE")),"empty name");
        rejected(()->DiscountFormPolicy.validate(new DiscountFormPolicy.Input("SAVE20","Hi", "AMOUNT",new BigDecimal("5.00"),null,BigDecimal.ZERO,
                0,LocalDateTime.of(2026,11,1,0,0),LocalDateTime.of(2026,12,1,0,0),"ACTIVE")),"usage cap 0");
        rejected(()->DiscountFormPolicy.validate(new DiscountFormPolicy.Input("SAVE20","Hi", "AMOUNT",new BigDecimal("5.00"),null,BigDecimal.ZERO,
                10,LocalDateTime.of(2026,12,1,0,0),LocalDateTime.of(2026,11,1,0,0),"ACTIVE")),"reverse dates");
        rejected(()->DiscountFormPolicy.validate(new DiscountFormPolicy.Input("SAVE20","Hi", "AMOUNT",new BigDecimal("5.00"),new BigDecimal("-2.00"),BigDecimal.ZERO,
                10,LocalDateTime.of(2026,11,1,0,0),LocalDateTime.of(2026,12,1,0,0),"ACTIVE")),"negative cap");
        rejected(()->DiscountFormPolicy.validateMerchandise(new BigDecimal("1.001")),"subcent merchandise");
        rejected(()->DiscountFormPolicy.validateMerchandise(new BigDecimal("-1")),"negative merchandise");
        LocalDateTime now=LocalDateTime.of(2026,11,15,12,0);
        BigDecimal discount=DiscountQuoteEvaluationPolicy.calculate("SAVE20",coupon("ACTIVE",0,5),new BigDecimal("100.00"),now);
        ok(discount.compareTo(new BigDecimal("20.00"))==0,"20 percent");
        ok(DiscountQuoteEvaluationPolicy.calculate("SAVE20",coupon("ACTIVE",0,5),new BigDecimal("300.00"),now)
                .compareTo(new BigDecimal("30.00"))==0,"max discount");
        rejected(()->DiscountQuoteEvaluationPolicy.calculate("SAVE20",coupon("INACTIVE",0,5),new BigDecimal("100.00"),now),"inactive");
        rejected(()->DiscountQuoteEvaluationPolicy.calculate("SAVE20",coupon("ACTIVE",5,5),new BigDecimal("100.00"),now),"exhausted");
        rejected(()->DiscountQuoteEvaluationPolicy.calculate("INVALID",coupon("ACTIVE",0,5),new BigDecimal("100.00"),now),"mismatched code");
        rejected(()->DiscountQuoteEvaluationPolicy.calculate("SAVE20",coupon("ACTIVE",0,5),new BigDecimal("9.00"),now),"minimum amount");
        rejected(()->DiscountQuoteEvaluationPolicy.calculate("SAVE20",coupon("ACTIVE",0,5),new BigDecimal("100.00"),
            LocalDateTime.of(2026,12,1,0,0)),"expired");
        System.out.println("CODE0074_DISCOUNT_POLICY_PASS="+count);
    }
}
