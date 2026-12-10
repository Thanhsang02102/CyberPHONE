package cyberphone.com.order.service;

import static org.junit.jupiter.api.Assertions.*;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import cyberphone.com.order.dto.*;
import cyberphone.com.security.integration.AccessRequestGate;
import cyberphone.com.order.service.impl.CheckoutPostRollbackRecoveryServiceImpl;

/** Runtime JUnit NOT_RUN here; JDK offline probe covers equivalent policy branches. */
class CheckoutPostTransactionDispositionServiceTest {
    private final AccessRequestGate.Principal principal = new AccessRequestGate.Principal(11, UUID.randomUUID());
    private final CheckoutWireRequest request = new CheckoutWireRequest("ABCDEF0123456789",
        new CheckoutIntent("DELIVERY","COD","Receiver","0912345678","Address",null,null,"VND",
            List.of(new CheckoutIntentLine(99,1))));
    private final CheckoutReplayData stored = new CheckoutReplayData(7,"CP-7","PENDING","UNPAID","NOT_STARTED");
    private final String exact = "Cannot insert duplicate key row in object 'dbo.SalesOrder' with unique index 'UX_SalesOrder_request_key'.";

    @Test void verifiedUniqueResolvesReplayAfterRollback() {
        AtomicInteger calls = new AtomicInteger();
        CheckoutPostRollbackRecoveryService recovery = (p,r,f)->{
            calls.incrementAndGet();
            assertEquals(CheckoutPostRollbackPolicy.Failure.UNIQUE_REQUEST_KEY_ROLLED_BACK,f);
            return new CheckoutPostRollbackRecoveryService.Resolution(
                CheckoutPostRollbackPolicy.Action.RETURN_EXISTING_ORDER,stored);
        };
        var svc = new CheckoutPostTransactionDispositionService(
            new CheckoutSqlServerUniqueRecoveryDispatcher(recovery), recovery);
        var result=svc.afterFailedUniqueInsert(principal,request,new SQLException(exact,"23000",2601));
        assertEquals(CheckoutPostTransactionDispositionService.Status.REPLAY_EXISTING_ORDER,result.status());
        assertEquals(stored,result.existingOrder());
        assertFalse(result.mayRetryInsertAutomatically());
        assertEquals(1,calls.get());
    }
    @Test void unrelatedUniqueNeverReadsOrder() {
        AtomicInteger calls = new AtomicInteger();
        CheckoutPostRollbackRecoveryService recovery=(p,r,f)->{
            calls.incrementAndGet(); throw new AssertionError("no read should occur");
        };
        var svc = new CheckoutPostTransactionDispositionService(
            new CheckoutSqlServerUniqueRecoveryDispatcher(recovery), recovery);
        var result=svc.afterFailedUniqueInsert(principal,request,
            new SQLException("Cannot insert duplicate key row in object 'dbo.SalesOrder' with unique index 'UX_SalesOrder_order_code'.","23000",2601));
        assertEquals(CheckoutPostTransactionDispositionService.Status.UNVERIFIED_SQL_FAILURE_NO_REPLAY,result.status());
        assertNull(result.existingOrder());
        assertEquals(0,calls.get());
    }
    @Test void unknownCommitNeverRetriesWriteWhenOrderAbsent() {
        CheckoutPostRollbackRecoveryService recovery=(p,r,f)->{
            assertEquals(CheckoutPostRollbackPolicy.Failure.COMMIT_OUTCOME_UNKNOWN,f);
            return new CheckoutPostRollbackRecoveryService.Resolution(
                CheckoutPostRollbackPolicy.Action.UNKNOWN_COMMIT_DO_NOT_AUTO_RETRY,null);
        };
        var svc = new CheckoutPostTransactionDispositionService(
            new CheckoutSqlServerUniqueRecoveryDispatcher(recovery), recovery);
        var result=svc.afterIndeterminateCommit(principal,request);
        assertEquals(CheckoutPostTransactionDispositionService.Status.COMMIT_UNKNOWN_DO_NOT_RETRY,result.status());
        assertFalse(result.mayRetryInsertAutomatically());
    }
    @Test void transactionStillActivePreventsOwnerScopedReplayRead() {
        AtomicInteger reads=new AtomicInteger();
        CheckoutReplayService replay=(p,r)->{
            reads.incrementAndGet();return new CheckoutReplayService.Lookup(
                CheckoutReplayService.Decision.REPLAY_SAME_REQUEST,stored);
        };
        var recovery=new CheckoutPostRollbackRecoveryServiceImpl(
            ()->{throw new IllegalStateException("transaction still active");},replay);
        var svc=new CheckoutPostTransactionDispositionService(
            new CheckoutSqlServerUniqueRecoveryDispatcher(recovery),recovery);
        assertThrows(IllegalStateException.class,()->svc.afterIndeterminateCommit(principal,request));
        assertThrows(IllegalStateException.class,()->svc.afterFailedUniqueInsert(
            principal,request,new SQLException(exact,"23000",2601)));
        assertEquals(0,reads.get());
    }
    @Test void disallowsExposureForNonReplayStatus() {
        assertThrows(IllegalArgumentException.class,()->new CheckoutPostTransactionDispositionService.Disposition(
            CheckoutPostTransactionDispositionService.Status.REJECT_KEY_REUSE,stored));
    }
}
