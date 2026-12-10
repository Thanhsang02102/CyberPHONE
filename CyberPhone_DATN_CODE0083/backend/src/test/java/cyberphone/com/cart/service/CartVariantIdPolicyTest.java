package cyberphone.com.cart.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** CODE0026 JUnit source; requires real Maven/JUnit for runtime assertions. */
class CartVariantIdPolicyTest {
    @Test void positiveBigintBoundaries() {
        assertEquals(1L, CartVariantIdPolicy.requirePositiveBigint("1"));
        assertEquals(Long.MAX_VALUE, CartVariantIdPolicy.requirePositiveBigint("9223372036854775807"));
        assertEquals(1L, CartVariantIdPolicy.requirePositiveBigint("000000001"));
    }
    @Test void invalidIdFormats() {
        for (String invalid : new String[] {"", "0", "00", "-1", "+1", " 1", "1 ",
                "1.0", "1e2", "0x1", "1/2", "9223372036854775808",
                "99999999999999999999", "00000000000000000001", "１", "①", "١", "1\n", "1\t"}) {
            assertThrows(CartVariantIdPolicy.InvalidVariantId.class,
                    () -> CartVariantIdPolicy.requirePositiveBigint(invalid));
        }
        assertThrows(CartVariantIdPolicy.InvalidVariantId.class,
                () -> CartVariantIdPolicy.requirePositiveBigint(null));
    }
}
