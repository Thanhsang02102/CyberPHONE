package cyberphone.com.discount;

import cyberphone.com.discount.service.DiscountFormPolicy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Future JUnit runner test; offline proof is tests/code0074/DiscountPolicyProbe.java. */
class DiscountFormPolicyTest {
    private DiscountFormPolicy.Input valid(){return new DiscountFormPolicy.Input("SAVE20","20 percent","PERCENT",
        new BigDecimal("20.00"),new BigDecimal("50000.00"),BigDecimal.ZERO,100,
        LocalDateTime.of(2026,11,1,0,0),LocalDateTime.of(2026,12,1,0,0),"ACTIVE");}
    @Test void acceptsValid() { assertEquals(valid(),DiscountFormPolicy.validate(valid())); }
    @Test void preventsPercentOverOneHundred(){
        var bad=new DiscountFormPolicy.Input("SAVE20","20 percent","PERCENT",new BigDecimal("101.00"),
            null,BigDecimal.ZERO,100,valid().startAt(),valid().endAt(),"ACTIVE");
        assertThrows(IllegalArgumentException.class,()->DiscountFormPolicy.validate(bad));
    }
    @Test void preventsSubcentMoney() { assertThrows(IllegalArgumentException.class,
        ()->DiscountFormPolicy.validateMerchandise(new BigDecimal("1.001"))); }
    @Test void deniesInvalidCode(){
        var f=valid();var bad=new DiscountFormPolicy.Input("lower",f.name(),f.discountType(),f.discountValue(),
        f.maxDiscount(),f.minMerchandiseAmount(),f.usageLimit(),f.startAt(),f.endAt(),f.status());
        assertThrows(IllegalArgumentException.class,()->DiscountFormPolicy.validate(bad));
    }
}
