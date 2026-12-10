package cyberphone.com.order.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.order.service.CheckoutTransactionBoundaryStatePolicy.*;

/** CODE0053 JUnit SOURCE; actual JUnit execution requires Maven/Spring runtime. */
class CheckoutTransactionBoundaryStatePolicyTest {
    @Test void markedRollbackOnlyMustNeverCommit() {
        assertEquals(Decision.ROLLBACK_ONLY_DO_NOT_COMMIT,
                CheckoutTransactionBoundaryStatePolicy.beforeCommit(false, RollbackOnlyObservation.MARKED));
    }
    @Test void completedStatusCanNeverBecomeCommittedResult() {
        for (RollbackOnlyObservation signal : RollbackOnlyObservation.values())
            assertEquals(Decision.ABORT_ALREADY_COMPLETED,
                    CheckoutTransactionBoundaryStatePolicy.beforeCommit(true, signal));
    }
    @Test void unknownStateDoesNotPretendToConfirmCommit() {
        assertEquals(Decision.MAY_ATTEMPT_COMMIT_NOT_PROVEN,
                CheckoutTransactionBoundaryStatePolicy.beforeCommit(false, RollbackOnlyObservation.UNKNOWN));
        assertEquals(Decision.MAY_ATTEMPT_COMMIT_NOT_PROVEN,
                CheckoutTransactionBoundaryStatePolicy.beforeCommit(false, RollbackOnlyObservation.NOT_MARKED));
    }
}
