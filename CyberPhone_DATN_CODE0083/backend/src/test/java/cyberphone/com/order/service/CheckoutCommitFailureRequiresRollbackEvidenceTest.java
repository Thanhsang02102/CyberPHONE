package cyberphone.com.order.service;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.order.dto.*;
import cyberphone.com.security.integration.AccessRequestGate;

/** CODE0065 JUnit source: no Spring runtime assertions. Transaction scopes are fakes.
 * SQL Server/Spring transaction completion and rollback semantics remain NOT_RUN.
 */
class CheckoutCommitFailureRequiresRollbackEvidenceTest {
    private static final CheckoutWireRequest REQUEST=new CheckoutWireRequest("CODE0065COMMITKEY11",
        new CheckoutIntent("DELIVERY","COD","Buyer","0912345678","Address",null,null,"VND",
            List.of(new CheckoutIntentLine(12,1))));
    private static final AccessRequestGate.Principal PRINCIPAL=new AccessRequestGate.Principal(41,
        UUID.fromString("a0910000-0000-0000-0000-000000000001"));
    private static final CheckoutReplayData ORDER=new CheckoutReplayData(20,"CP-20","PENDING","UNPAID","NOT_STARTED");

    private static CheckoutProgrammaticTransactionSupervisor supervisor(boolean failsDuringCommit,
            boolean commitCompleted, AtomicInteger rollbackCalls, AtomicInteger recoveryReads) {
        CheckoutProgrammaticTransactionSupervisor.TransactionBoundary transaction=()->new
            CheckoutProgrammaticTransactionSupervisor.TransactionBoundary.Scope() {
                boolean completed;
                @Override public void commit() {
                    completed=commitCompleted;
                    if (failsDuringCommit) throw new IllegalStateException("flush at commit",
                        new SQLException("Cannot insert duplicate key row in object 'dbo.SalesOrder' with unique index 'UX_SalesOrder_request_key'.", "23000",2601));
                    completed=true;
                }
                @Override public void rollback() {rollbackCalls.incrementAndGet();completed=true;}
                @Override public boolean isCompleted(){return completed;}
            };
        CheckoutPostRollbackRecoveryService recovery=(p,r,k)->{
            recoveryReads.incrementAndGet();
            return new CheckoutPostRollbackRecoveryService.Resolution(
                CheckoutPostRollbackPolicy.Action.RETURN_EXISTING_ORDER,ORDER);
        };
        return new CheckoutProgrammaticTransactionSupervisor(transaction,
            (p,r)->new CheckoutAtomicSubmitService.Result(CheckoutAtomicSubmitService.Outcome.CREATED,ORDER),
            new CheckoutPostTransactionDispositionService(new CheckoutSqlServerUniqueRecoveryDispatcher(recovery),recovery),
            ()->{});
    }
    @Test void completedTransactionWithoutRollbackProofMustNeverReplay() {
        var rollback=new AtomicInteger();var reads=new AtomicInteger();
        var result=supervisor(true,true,rollback,reads).submitOnce(PRINCIPAL,REQUEST);
        assertEquals(CheckoutProgrammaticTransactionSupervisor.Code.COMMIT_FAILURE_UNVERIFIED_NO_RETRY,result.code());
        assertNull(result.order());assertEquals(0,reads.get());assertEquals(0,rollback.get());
        assertFalse(result.mayRetryInsertAutomatically());
    }
    @Test void incompleteCommitNeverReadsOrRetries() {
        var reads=new AtomicInteger();var result=supervisor(true,false,new AtomicInteger(),reads).submitOnce(PRINCIPAL,REQUEST);
        assertEquals(CheckoutProgrammaticTransactionSupervisor.Code.COMMIT_COMPLETION_UNCONFIRMED_NO_RETRY,result.code());
        assertNull(result.order());assertEquals(0,reads.get());assertFalse(result.mayRetryInsertAutomatically());
    }
    @Test void normalCommitStillReturnsCreated() {
        var reads=new AtomicInteger();var result=supervisor(false,true,new AtomicInteger(),reads).submitOnce(PRINCIPAL,REQUEST);
        assertEquals(CheckoutProgrammaticTransactionSupervisor.Code.CREATED,result.code());
        assertEquals(0,reads.get());assertEquals(ORDER,result.order());
    }
}
