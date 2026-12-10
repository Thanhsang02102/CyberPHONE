package cyberphone.com.cart.service;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.security.integration.AccessRequestGate;

/** CODE0024 JUnit 5 policy-only candidate. This does NOT exercise INSERT or UPDATE. */
class SelfCartPutPreflightServiceTest {
    private static final AccessRequestGate.Principal SELF=new AccessRequestGate.Principal(7L,UUID.randomUUID());
    @Test void acceptsOnlyQuantity1Through20AndTrustedPrincipal() {
        var sut=new SelfCartPutPreflightService(uid->uid==7,
            id->new SelfCartPutPreflightService.VariantStatus(true,true,true));
        assertEquals(1,sut.prepare(SELF,88,1).quantity());
        assertEquals(20,sut.prepare(SELF,88,20).quantity());
        assertEquals(7L,sut.prepare(SELF,88,2).verifiedUserId());
        assertThrows(IllegalArgumentException.class,()->sut.prepare(SELF,88,0));
        assertThrows(IllegalArgumentException.class,()->sut.prepare(SELF,88,21));
        assertThrows(IllegalArgumentException.class,()->sut.prepare(SELF,0,1));
    }
    @Test void nonCustomerRejected() {
        var sut=new SelfCartPutPreflightService(uid->false,id->{fail("should not touch SKU");return null;});
        assertThrows(SelfCartPutPreflightService.Forbidden.class,()->sut.prepare(SELF,88,2));
    }
    @Test void missingOrInactiveSkuRejected() {
        var missing=new SelfCartPutPreflightService(uid->true,
            id->new SelfCartPutPreflightService.VariantStatus(false,false,false));
        assertThrows(SelfCartPutPreflightService.VariantNotFound.class,()->missing.prepare(SELF,88,1));
        var inactive=new SelfCartPutPreflightService(uid->true,
            id->new SelfCartPutPreflightService.VariantStatus(true,false,true));
        assertThrows(SelfCartPutPreflightService.InactiveSkuOrProduct.class,()->inactive.prepare(SELF,88,1));
    }
}
