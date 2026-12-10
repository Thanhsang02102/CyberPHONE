package cyberphone.com.discount.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import cyberphone.com.order.dto.CheckoutCouponSnapshot;

/** Executed by CODE0064 direct-JVM probe; JUnit engine remains NOT_RUN. */
public class DiscountQuoteEvaluationPolicyTest {
    private static final LocalDateTime NOW=LocalDateTime.of(2026,11,21,9,0);
    private static int checks;
    static CheckoutCouponSnapshot coupon(String type,String value) {
        return new CheckoutCouponSnapshot(11L,"SAVE", "ACTIVE", type, new BigDecimal(value),
                null,new BigDecimal("100.00"),3,1,0,NOW.minusDays(1),NOW.plusDays(1));
    }
    private static CheckoutCouponSnapshot replace(CheckoutCouponSnapshot c, String status,
            Integer limit, int used, LocalDateTime from, LocalDateTime until,
            BigDecimal cap,BigDecimal min) {
        return new CheckoutCouponSnapshot(c.id(),c.code(),status,c.type(),c.value(),
                cap,min,limit,used,c.version(),from,until);
    }
    private static void equal(String expected,BigDecimal actual) {
        if (!new BigDecimal(expected).equals(actual)) throw new AssertionError(expected+" != "+actual);
        checks++;
    }
    private static void deny(String label,Runnable call) {
        try {call.run();} catch (IllegalStateException expected) {checks++;return;}
        throw new AssertionError("unsafe voucher accepted: "+label);
    }
    private static BigDecimal calc(CheckoutCouponSnapshot c, BigDecimal sum,LocalDateTime now) {
        return DiscountQuoteEvaluationPolicy.calculate("SAVE", c, sum, now);
    }
    @Test public void validAndBoundaries() {
        equal("12.35",calc(coupon("PERCENT","12.35"),new BigDecimal("100.00"),NOW));
        equal("0.01",calc(coupon("PERCENT","0.01"),new BigDecimal("100.00"),NOW));
        equal("3.33",calc(coupon("PERCENT","3.33"),new BigDecimal("100.00"),NOW));
        equal("1.01",calc(coupon("PERCENT","1.00"),new BigDecimal("100.50"),NOW));
        equal("100.00",calc(coupon("AMOUNT","150.00"),new BigDecimal("100.00"),NOW));
        var cap=replace(coupon("AMOUNT","75.00"),"ACTIVE",3,1,NOW.minusDays(1),NOW.plusDays(1),
                new BigDecimal("25.00"),new BigDecimal("100.00"));
        equal("25.00",calc(cap,new BigDecimal("180.00"),NOW));
        equal("20.00",calc(coupon("PERCENT","20.00"),new BigDecimal("100.00"),NOW.minusDays(1)));
    }
    @Test public void rejectionAndNoMutation() {
        var base=coupon("PERCENT","20.00");
        deny("missing",()->calc(null,new BigDecimal("100"),NOW));
        deny("code mismatch",()->DiscountQuoteEvaluationPolicy.calculate("OTHER",base,new BigDecimal("100"),NOW));
        deny("inactive",()->calc(replace(base,"DISABLED",3,1,base.starts(),base.ends(),null,base.minimum()),new BigDecimal("100"),NOW));
        deny("exhausted",()->calc(replace(base,"ACTIVE",1,1,base.starts(),base.ends(),null,base.minimum()),new BigDecimal("100"),NOW));
        deny("negative usage",()->calc(replace(base,"ACTIVE",3,-1,base.starts(),base.ends(),null,base.minimum()),new BigDecimal("100"),NOW));
        deny("start-exclusive",()->calc(base,new BigDecimal("100"),base.starts().minusNanos(1)));
        deny("end-exclusive",()->calc(base,new BigDecimal("100"),base.ends()));
        deny("invalid interval",()->calc(replace(base,"ACTIVE",3,1,NOW,NOW,null,base.minimum()),new BigDecimal("100"),NOW));
        deny("minimum",()->calc(base,new BigDecimal("99.99"),NOW));
        deny("percent over 100",()->calc(coupon("PERCENT","100.01"),new BigDecimal("100"),NOW));
        deny("unknown type",()->calc(coupon("OTHER","10.00"),new BigDecimal("100"),NOW));
        deny("subcent",()->calc(coupon("AMOUNT","1.001"),new BigDecimal("100"),NOW));
        deny("negative cap",()->calc(replace(base,"ACTIVE",3,1,base.starts(),base.ends(),new BigDecimal("-1.00"),base.minimum()),new BigDecimal("100"),NOW));
        deny("negative merchandise",()->calc(base,new BigDecimal("-1.00"),NOW));
        if (base.usageCount()!=1 || !"ACTIVE".equals(base.status())) throw new AssertionError("voucher snapshot mutated");
        checks++;
    }
    public static int count() {return checks;}
}
