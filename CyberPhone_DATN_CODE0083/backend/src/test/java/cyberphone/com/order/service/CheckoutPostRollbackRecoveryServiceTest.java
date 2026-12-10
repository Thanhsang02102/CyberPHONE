package cyberphone.com.order.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import cyberphone.com.order.dto.*;
import cyberphone.com.order.service.impl.CheckoutPostRollbackRecoveryServiceImpl;
import cyberphone.com.security.integration.AccessRequestGate;

/** Real JUnit execution pending owner Maven; JDK standalone analog is run in qa/java. */
class CheckoutPostRollbackRecoveryServiceTest {
    private final AccessRequestGate.Principal trusted=new AccessRequestGate.Principal(5, UUID.randomUUID());
    private final CheckoutWireRequest request=new CheckoutWireRequest("ABCDEF0123456789",
        new CheckoutIntent("DELIVERY","COD","Receiver","0912345678","Address",null,null,"VND",
            List.of(new CheckoutIntentLine(12,1))));
    private final CheckoutReplayData stored=new CheckoutReplayData(10,"CP-10","PENDING","UNPAID","NOT_STARTED");
    @Test void refusesReadWhilePreviousTransactionOpen() {
        AtomicInteger reads=new AtomicInteger();
        CheckoutReplayService replay=(p,r)->{reads.incrementAndGet();return new CheckoutReplayService.Lookup(
            CheckoutReplayService.Decision.REPLAY_SAME_REQUEST,stored);};
        var svc=new CheckoutPostRollbackRecoveryServiceImpl(
            ()->{throw new IllegalStateException("previous TX active");}, replay);
        assertThrows(IllegalStateException.class,()->svc.resolveAfterCompletedTransaction(trusted,request,
            CheckoutPostRollbackPolicy.Failure.UNIQUE_REQUEST_KEY_ROLLED_BACK));
        assertEquals(0,reads.get());
    }
    @Test void sameRequestReplaysOnlyAfterCompletion() {
        CheckoutReplayService replay=(p,r)->new CheckoutReplayService.Lookup(
            CheckoutReplayService.Decision.REPLAY_SAME_REQUEST,stored);
        var svc=new CheckoutPostRollbackRecoveryServiceImpl(()->{},replay);
        var answer=svc.resolveAfterCompletedTransaction(trusted,request,
            CheckoutPostRollbackPolicy.Failure.COMMIT_OUTCOME_UNKNOWN);
        assertEquals(CheckoutPostRollbackPolicy.Action.RETURN_EXISTING_ORDER,answer.action());
        assertEquals(stored,answer.existingOrder());
    }
    @Test void missingRowAfterUnknownCommitForbidsRetry() {
        CheckoutReplayService replay=(p,r)->new CheckoutReplayService.Lookup(
            CheckoutReplayService.Decision.NO_EXISTING_ORDER,null);
        var answer=new CheckoutPostRollbackRecoveryServiceImpl(()->{},replay)
            .resolveAfterCompletedTransaction(trusted,request,CheckoutPostRollbackPolicy.Failure.COMMIT_OUTCOME_UNKNOWN);
        assertEquals(CheckoutPostRollbackPolicy.Action.UNKNOWN_COMMIT_DO_NOT_AUTO_RETRY,answer.action());
        assertNull(answer.existingOrder());
    }
    @Test void changedHashNeverExposesAnOrder() {
        CheckoutReplayService replay=(p,r)->new CheckoutReplayService.Lookup(
            CheckoutReplayService.Decision.KEY_REUSE_CONFLICT,null);
        var answer=new CheckoutPostRollbackRecoveryServiceImpl(()->{},replay)
            .resolveAfterCompletedTransaction(trusted,request,CheckoutPostRollbackPolicy.Failure.UNIQUE_REQUEST_KEY_ROLLED_BACK);
        assertEquals(CheckoutPostRollbackPolicy.Action.REJECT_KEY_REUSE,answer.action());
        assertNull(answer.existingOrder());
    }
}
