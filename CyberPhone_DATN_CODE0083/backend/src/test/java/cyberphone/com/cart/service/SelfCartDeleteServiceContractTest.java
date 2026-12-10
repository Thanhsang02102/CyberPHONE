package cyberphone.com.cart.service;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.cart.service.impl.SelfCartDeleteServiceImpl;
import cyberphone.com.security.integration.AccessRequestGate;

/** CODE0024 JUnit 5 candidate; real Maven/JUnit NOT_RUN in handoff environment. */
class SelfCartDeleteServiceContractTest {
    private static final AccessRequestGate.Principal SELF=new AccessRequestGate.Principal(7L, UUID.randomUUID());
    @Test void repeatedDeleteOnlyUsesVerifiedOwnerAndIsIdempotent() {
        AtomicInteger calls=new AtomicInteger();
        var sut=new SelfCartDeleteServiceImpl(uid->uid==7L,uid->uid==7L,(uid,vid)->{
            assertEquals(7L,uid);assertEquals(88L,vid);
            return calls.getAndIncrement()==0?1:0;
        });
        sut.deleteForVerifiedSelf(SELF,88L);sut.deleteForVerifiedSelf(SELF,88L);
        assertEquals(2,calls.get());
    }
    @Test void missingCustomerRoleNeverCallsRepository() {
        AtomicInteger calls=new AtomicInteger();
        var sut=new SelfCartDeleteServiceImpl(uid->true,uid->false,(uid,vid)->{calls.incrementAndGet();return 1;});
        assertThrows(SelfCartDeleteService.Forbidden.class,()->sut.deleteForVerifiedSelf(SELF,88));
        assertEquals(0,calls.get());
    }
    @Test void invalidVariantRejectedBeforeDatabase() {
        var sut=new SelfCartDeleteServiceImpl(uid->true,uid->true,(uid,vid)->{fail("should not mutate");return 0;});
        assertThrows(IllegalArgumentException.class,()->sut.deleteForVerifiedSelf(SELF,0));
    }
    @Test void inactiveUserIsRejectedBeforeRoleOrWrite() {
        AtomicInteger downstream=new AtomicInteger();
        var sut=new SelfCartDeleteServiceImpl(uid->false,
            uid->{downstream.incrementAndGet();return true;},
            (uid,vid)->{downstream.incrementAndGet();return 1;});
        assertThrows(SelfCartDeleteService.Forbidden.class,()->sut.deleteForVerifiedSelf(SELF,88));
        assertEquals(0,downstream.get());
    }
    @Test void lockAlwaysPrecedesRoleAndDelete() {
        StringBuilder order=new StringBuilder();
        var sut=new SelfCartDeleteServiceImpl(uid->{order.append('L');return true;},
            uid->{order.append('R');return true;},
            (uid,vid)->{order.append('D');return 1;});
        sut.deleteForVerifiedSelf(SELF,88);
        assertEquals("LRD",order.toString());
    }
    @Test void brokenUniqueInvariantFailsClosed() {
        var sut=new SelfCartDeleteServiceImpl(uid->true,uid->true,(uid,vid)->2);
        assertThrows(IllegalStateException.class,()->sut.deleteForVerifiedSelf(SELF,88));
    }
}
