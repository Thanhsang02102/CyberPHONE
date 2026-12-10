package cyberphone.com.cart.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.security.integration.AccessRequestGate;
import cyberphone.com.cart.service.impl.SelfCartReadServiceImpl;

/** Maven/JUnit source-only: NOT_RUN until real project dependencies are present. */
class SelfCartReadServiceContractTest {
    private static final Clock CLOCK=Clock.fixed(Instant.parse("2026-11-19T12:00:00Z"),ZoneOffset.UTC);
    private static final AccessRequestGate.Principal SELF=new AccessRequestGate.Principal(7,UUID.randomUUID());
    private static SelfCartReadService.CartRow row(long user, String status,int qty,Integer stock){
        return new SelfCartReadService.CartRow(user,91L,qty,status,9L,"ACTIVE",2L,
            new BigDecimal("200.00"),null,null,null,stock,0);
    }
    private static final List<SelfCartReadService.CategoryRow> CATS=List.of(
            new SelfCartReadService.CategoryRow(2L,null,"ACTIVE"));
    private static SelfCartReadService service(boolean customer, SelfCartReadService.CartRow row){
        return new SelfCartReadServiceImpl(u->customer,u->new SelfCartReadService.CartSnapshot(List.of(row),CATS),CLOCK);
    }
    @Test void selfCustomerReadsAdvisoryPriceAndDoesNotReserve(){
        var data=service(true,row(7,"ACTIVE",2,3)).getForVerifiedSelf(SELF);
        assertTrue(data.cartDoesNotReserveStock());
        assertTrue(data.items().get(0).availableForCheckout());
        assertEquals("200.00",data.items().get(0).displayPrice());
    }
    @Test void nonCustomerDeniedBeforeReadingCart(){
        assertThrows(SelfCartReadService.Forbidden.class,
            ()->service(false,row(7,"ACTIVE",1,1)).getForVerifiedSelf(SELF));
    }
    @Test void otherUserCartRowRejected(){
        assertThrows(IllegalStateException.class,
            ()->service(true,row(8,"ACTIVE",1,1)).getForVerifiedSelf(SELF));
    }
    @Test void inactiveSkuRemainsVisibleButIsNotCheckoutEligible(){
        var item=service(true,row(7,"INACTIVE",1,5)).getForVerifiedSelf(SELF).items().get(0);
        assertFalse(item.availableForCheckout());
        assertNull(item.displayPrice());
    }
    @Test void soldOutNeverReservesInventory(){
        assertFalse(service(true,row(7,"ACTIVE",2,0)).getForVerifiedSelf(SELF)
            .items().get(0).availableForCheckout());
    }
}
