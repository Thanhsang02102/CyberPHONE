package cyberphone.com.cart.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;
import cyberphone.com.cart.service.impl.SelfCartPutServiceImpl;
import cyberphone.com.security.integration.AccessRequestGate;

/** JUnit SOURCE ONLY; execute with real Maven on owner machine. */
class SelfCartPutServiceContractTest {
    final AccessRequestGate.Principal me=new AccessRequestGate.Principal(41L,UUID.randomUUID());
    @Test void insertsUpdatesAndKeepsSingleRow() {
        Map<String,Integer> stored=new HashMap<>();
        AtomicInteger locks=new AtomicInteger();
        var preflight=new SelfCartPutPreflightService(uid->uid==41L,
             v->new SelfCartPutPreflightService.VariantStatus(v==50L,true,true));
        SelfCartPutService service=new SelfCartPutServiceImpl(uid->{locks.incrementAndGet();return uid==41L;},
             preflight,(u,v,q)->stored.put(u+":"+v,q));
        var first=service.putForVerifiedSelf(me,50,3);
        assertEquals("50",first.variantId());
        assertEquals(3,first.quantity());
        assertEquals(3,stored.get("41:50").intValue());
        service.putForVerifiedSelf(me,50,20);
        service.putForVerifiedSelf(me,50,20);
        assertEquals(1,stored.size());
        assertEquals(20,stored.get("41:50").intValue());
        assertEquals(3,locks.get());
    }
    @Test void refusesBadQuantityBeforeAnyDatabasePort() {
        AtomicInteger reads=new AtomicInteger();
        var preflight=new SelfCartPutPreflightService(u->{reads.incrementAndGet();return true;},
             v->{reads.incrementAndGet();return new SelfCartPutPreflightService.VariantStatus(true,true,true);});
        SelfCartPutService service=new SelfCartPutServiceImpl(u->{reads.incrementAndGet();return true;},
             preflight,(u,v,q)->fail("bad request reached write port"));
        assertThrows(IllegalArgumentException.class,()->service.putForVerifiedSelf(me,50,0));
        assertThrows(IllegalArgumentException.class,()->service.putForVerifiedSelf(me,50,21));
        assertThrows(IllegalArgumentException.class,()->service.putForVerifiedSelf(me,0,1));
        assertEquals(0,reads.get());
    }
    @Test void invalidRoleOrSkuNeverWrites() {
        AtomicInteger writes=new AtomicInteger();
        var denied=new SelfCartPutServiceImpl(u->true,
             new SelfCartPutPreflightService(u->false,v->{throw new AssertionError("must fail before variant read");}),
             (u,v,q)->writes.incrementAndGet());
        assertThrows(SelfCartPutPreflightService.Forbidden.class,
             ()->denied.putForVerifiedSelf(me,50,2));
        var missing=new SelfCartPutServiceImpl(u->true,
             new SelfCartPutPreflightService(u->true,v->new SelfCartPutPreflightService.VariantStatus(false,false,false)),
             (u,v,q)->writes.incrementAndGet());
        assertThrows(SelfCartPutPreflightService.VariantNotFound.class,
             ()->missing.putForVerifiedSelf(me,50,2));
        assertEquals(0,writes.get());
    }
    @Test void transactionBoundaryIsOnServiceMethod() throws Exception {
        assertNotNull(SelfCartPutServiceImpl.class.getMethod("putForVerifiedSelf",
          AccessRequestGate.Principal.class,long.class,int.class).getAnnotation(Transactional.class));
    }
}
