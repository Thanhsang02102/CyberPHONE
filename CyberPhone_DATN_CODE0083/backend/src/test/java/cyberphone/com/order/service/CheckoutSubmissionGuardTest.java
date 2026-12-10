package cyberphone.com.order.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.order.dto.*;
import cyberphone.com.order.service.impl.CheckoutSubmissionGuardImpl;
import cyberphone.com.security.integration.AccessRequestGate;

/** Source JUnit only in CODE0034; run with actual Maven/JUnit before promotion. */
class CheckoutSubmissionGuardTest {
    private final AccessRequestGate.Principal principal = new AccessRequestGate.Principal(71,UUID.randomUUID());
    private CheckoutWireRequest request() {
        return new CheckoutWireRequest("ABCDEFGH12345678",new CheckoutIntent("PICKUP","QR",
                "Nguyễn A","0912345678",null,null,null,"VND",
                List.of(new CheckoutIntentLine(8,2),new CheckoutIntentLine(4,1))));
    }
    private CheckoutSubmissionGuardImpl guard(List<String> events, boolean role,
                                              CheckoutReplayService.Lookup lookup) {
        return new CheckoutSubmissionGuardImpl(
                owner->{events.add("lock");return true;},
                owner->{events.add("role");return role;},
                (verified,req)->{events.add("replay");return lookup;},
                owner->{events.add("cart");return List.of(
                        new CheckoutOwnedCartLine(71,8,2),new CheckoutOwnedCartLine(71,4,1));},
                ids->{events.add("stock");assertEquals(List.of(4L,8L),ids);
                        return List.of(new CheckoutStockSnapshot(4,10,2,8,0),
                                       new CheckoutStockSnapshot(8,10,3,7,0));});
    }
    @Test void firstRequestLocksUserThenRoleThenReplayCartAndStock() {
        var events=new ArrayList<String>();
        var observed=guard(events,true,new CheckoutReplayService.Lookup(
                CheckoutReplayService.Decision.NO_EXISTING_ORDER,null)).inspectLocked(principal,request());
        assertEquals(CheckoutSubmissionGuard.Stage.NEEDS_AUTHORITATIVE_PRICE_AND_COMMIT,observed.stage());
        assertEquals(List.of("lock","role","replay","cart","stock"),events);
        assertNull(observed.replay());
    }
    @Test void roleRevocationPreventsReadingOrderAndCart() {
        var events=new ArrayList<String>();
        assertThrows(CheckoutSubmissionGuard.Forbidden.class,()->guard(events,false,
                new CheckoutReplayService.Lookup(CheckoutReplayService.Decision.NO_EXISTING_ORDER,null))
                .inspectLocked(principal,request()));
        assertEquals(List.of("lock","role"),events);
    }
    @Test void replayDoesNotRequireCurrentCart() {
        var events=new ArrayList<String>();
        var earlier=new CheckoutReplayData(88,"CP88","PENDING","UNPAID","PENDING");
        var observed=guard(events,true,new CheckoutReplayService.Lookup(
                CheckoutReplayService.Decision.REPLAY_SAME_REQUEST,earlier))
                .inspectLocked(principal,request());
        assertEquals(earlier,observed.replay());
        assertEquals(List.of("lock","role","replay"),events);
    }
    @Test void sameKeyDifferentBodyMustNotReadCart() {
        var events=new ArrayList<String>();
        assertThrows(CheckoutSubmissionGuard.KeyReuseConflict.class,()->guard(events,true,
                new CheckoutReplayService.Lookup(CheckoutReplayService.Decision.KEY_REUSE_CONFLICT,null))
                .inspectLocked(principal,request()));
        assertEquals(List.of("lock","role","replay"),events);
    }
    @Test void ambiguousCommitNeverAutoRetries() {
        var missing=new CheckoutReplayService.Lookup(CheckoutReplayService.Decision.NO_EXISTING_ORDER,null);
        assertEquals(CheckoutPostRollbackPolicy.Action.UNKNOWN_COMMIT_DO_NOT_AUTO_RETRY,
                CheckoutPostRollbackPolicy.decide(CheckoutPostRollbackPolicy.Failure.COMMIT_OUTCOME_UNKNOWN,missing));
    }
}
