package cyberphone.com.order.service;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.order.dto.*;
import cyberphone.com.security.integration.AccessRequestGate;

/** JUnit SOURCE ONLY; programmatic transaction fakes are not SQL Server semantics. */
class CheckoutProgrammaticTransactionSupervisorTest {
    private static final CheckoutWireRequest REQUEST=new CheckoutWireRequest("CODE0052REPLAYKEY9",
        new CheckoutIntent("DELIVERY","COD","Buyer","0912345678","Address",null,null,"VND",
            List.of(new CheckoutIntentLine(12,1))));
    private static final AccessRequestGate.Principal PRINCIPAL=
        new AccessRequestGate.Principal(41,UUID.fromString("a0910000-0000-0000-0000-000000000001"));
    private static final CheckoutReplayData ORDER=new CheckoutReplayData(20,"CP-20","PENDING","UNPAID","NOT_STARTED");

    @Test void commitSuccessDoesNotAttemptRecoveryOrRetry() {
        AtomicInteger commit=new AtomicInteger(),lookup=new AtomicInteger(),write=new AtomicInteger();
        CheckoutProgrammaticTransactionSupervisor.TransactionBoundary boundary=()->new
            CheckoutProgrammaticTransactionSupervisor.TransactionBoundary.Scope() {
                boolean completed;
                @Override public void commit(){commit.incrementAndGet();completed=true;}
                @Override public void rollback(){completed=true;}
                @Override public boolean isCompleted(){return completed;}
            };
        CheckoutAtomicSubmitService submitter=(p,r)->{
            write.incrementAndGet();
            return new CheckoutAtomicSubmitService.Result(CheckoutAtomicSubmitService.Outcome.CREATED,ORDER);
        };
        CheckoutPostRollbackRecoveryService recovery=(p,r,k)->{
            lookup.incrementAndGet();
            return new CheckoutPostRollbackRecoveryService.Resolution(
                CheckoutPostRollbackPolicy.Action.RETURN_EXISTING_ORDER,ORDER);
        };
        var disposition=new CheckoutPostTransactionDispositionService(
            new CheckoutSqlServerUniqueRecoveryDispatcher(recovery),recovery);
        var supervisor=new CheckoutProgrammaticTransactionSupervisor(boundary,submitter,disposition,()->{});
        var result=supervisor.submitOnce(PRINCIPAL,REQUEST);
        assertEquals(CheckoutProgrammaticTransactionSupervisor.Code.CREATED,result.code());
        assertEquals(1,write.get());
        assertEquals(1,commit.get());
        assertEquals(0,lookup.get());
        assertFalse(result.mayRetryInsertAutomatically());
    }
    @Test void ambiguousCommitWithoutClosureDoesNotReadOrder() {
        AtomicInteger reads=new AtomicInteger();
        CheckoutProgrammaticTransactionSupervisor.TransactionBoundary boundary=()->new
            CheckoutProgrammaticTransactionSupervisor.TransactionBoundary.Scope() {
                @Override public void commit(){throw new RuntimeException(
                    new SQLException("lost ACK","08S01",0));}
                @Override public void rollback(){}
                @Override public boolean isCompleted(){return false;}
            };
        CheckoutAtomicSubmitService submitter=(p,r)->new CheckoutAtomicSubmitService.Result(
            CheckoutAtomicSubmitService.Outcome.CREATED,ORDER);
        CheckoutPostRollbackRecoveryService recovery=(p,r,k)->{
            reads.incrementAndGet();
            return new CheckoutPostRollbackRecoveryService.Resolution(
                CheckoutPostRollbackPolicy.Action.RETURN_EXISTING_ORDER,ORDER);
        };
        var disposition=new CheckoutPostTransactionDispositionService(
            new CheckoutSqlServerUniqueRecoveryDispatcher(recovery),recovery);
        var supervisor=new CheckoutProgrammaticTransactionSupervisor(boundary,submitter,disposition,()->{});
        var result=supervisor.submitOnce(PRINCIPAL,REQUEST);
        assertEquals(CheckoutProgrammaticTransactionSupervisor.Code.COMMIT_COMPLETION_UNCONFIRMED_NO_RETRY,
                result.code());
        assertNull(result.order());
        assertEquals(0,reads.get());
    }
}
