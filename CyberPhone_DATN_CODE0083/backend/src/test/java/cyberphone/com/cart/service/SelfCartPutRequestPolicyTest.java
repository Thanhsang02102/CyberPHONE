package cyberphone.com.cart.service;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** CODE0025: standard JUnit source. Requires Maven runtime to execute. */
class SelfCartPutRequestPolicyTest {
    @Test void acceptsOnlyCanonicalIntegersWithinRange() {
        assertEquals(1,SelfCartPutRequestPolicy.requireQuantityOnly(Map.of("quantity",1)).quantity());
        assertEquals(20,SelfCartPutRequestPolicy.requireQuantityOnly(Map.of("quantity",20)).quantity());
    }

    @Test void rejectsCoercionAndOutOfRangeNumbers() {
        for (Object invalid : List.of(0,-1,21,200,1L,1.0,1.5,BigInteger.ONE,"2",true)) {
            assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                    ()->SelfCartPutRequestPolicy.requireQuantityOnly(Map.of("quantity",invalid)));
        }
    }

    @Test void rejectsMissingExtraAndNonObjectBodies() {
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                ()->SelfCartPutRequestPolicy.requireQuantityOnly(null));
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                ()->SelfCartPutRequestPolicy.requireQuantityOnly(Map.of()));
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                ()->SelfCartPutRequestPolicy.requireQuantityOnly(Map.of("quantity",1,"userId",99)));
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                ()->SelfCartPutRequestPolicy.requireQuantityOnly(Map.of("Quantity",1)));
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                ()->SelfCartPutRequestPolicy.requireQuantityOnly(List.of(1)));
        assertThrows(SelfCartPutRequestPolicy.InvalidBody.class,
                ()->SelfCartPutRequestPolicy.requireQuantityOnly("{\"quantity\":2}"));
    }
}
