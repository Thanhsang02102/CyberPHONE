package cyberphone.com.order.service;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import cyberphone.com.order.dto.*;
import cyberphone.com.order.service.CheckoutProgrammaticTransactionSupervisor.*;
import cyberphone.com.security.integration.AccessRequestGate;

/**
 * CODE0061: completed != rolled back. A completed-at-entry scope cannot authorize
 * a post-failure owner lookup: completion could have followed a prior commit.
 * Offline runner calls these same @Test methods, without a JUnit engine.
 * This is a boundary-double test, not Spring/SQL Server evidence.
 */
class CheckoutRollbackCompletionEvidenceTest {
    private static final AccessRequestGate.Principal OWNER = new AccessRequestGate.Principal(
            57, UUID.fromString("a0910000-0000-0000-0000-000000000061"));
    private static final CheckoutWireRequest REQUEST = new CheckoutWireRequest("CODE0061REPLAYKEY9",
            new CheckoutIntent("DELIVERY", "COD", "Buyer", "0912345678", "Address",
                    null, null, "VND", List.of(new CheckoutIntentLine(12, 1))));
    private static final CheckoutReplayData ORDER =
            new CheckoutReplayData(61, "CP-61", "PENDING", "UNPAID", "NOT_STARTED");
    private static final String UNIQUE_MESSAGE =
            "Cannot insert duplicate key row in object 'dbo.SalesOrder' with unique index "
            + "'UX_SalesOrder_request_key'. The duplicate key value is (key).";

    enum Work { UNIQUE_FAILURE, OTHER_FAILURE, ROLLBACK_ONLY }
    enum Read { NORMAL, THROW_BEFORE, THROW_AFTER }
    enum Rollback { SUCCESS, INCOMPLETE, THROW }

    static final class Scenario implements TransactionBoundary.Scope {
        final Work work;
        final Read read;
        final Rollback rollbackBehavior;
        final boolean initiallyCompleted;
        final boolean blockAfterRollback;
        boolean completed;
        int begins, submits, commits, rollbacks, statusReads, gates, recoveryReads;

        Scenario(Work work, boolean initiallyCompleted, Read read,
                 Rollback rollbackBehavior, boolean blockAfterRollback) {
            this.work = work;
            this.initiallyCompleted = initiallyCompleted;
            this.completed = initiallyCompleted;
            this.read = read;
            this.rollbackBehavior = rollbackBehavior;
            this.blockAfterRollback = blockAfterRollback;
        }
        @Override public void commit() { commits++; throw new AssertionError("commit forbidden"); }
        @Override public void rollback() {
            rollbacks++;
            if (rollbackBehavior == Rollback.THROW) throw new IllegalStateException("rollback failed");
            if (rollbackBehavior == Rollback.SUCCESS) completed = true;
        }
        @Override public boolean isCompleted() {
            statusReads++;
            if (read == Read.THROW_BEFORE && statusReads == 1)
                throw new IllegalStateException("completion status unavailable before rollback");
            if (read == Read.THROW_AFTER && statusReads == 2)
                throw new IllegalStateException("completion status unavailable after rollback");
            return completed;
        }
        @Override public CheckoutTransactionBoundaryStatePolicy.RollbackOnlyObservation
        rollbackOnlyObservation() {
            return work == Work.ROLLBACK_ONLY
                    ? CheckoutTransactionBoundaryStatePolicy.RollbackOnlyObservation.MARKED
                    : CheckoutTransactionBoundaryStatePolicy.RollbackOnlyObservation.NOT_MARKED;
        }

        Outcome run() {
            CheckoutPostRollbackRecoveryService replay = (principal, original, failure) -> {
                recoveryReads++;
                if (principal != OWNER || original != REQUEST)
                    throw new AssertionError("recovery must retain principal and original request");
                return new CheckoutPostRollbackRecoveryService.Resolution(
                        CheckoutPostRollbackPolicy.Action.RETURN_EXISTING_ORDER, ORDER);
            };
            CheckoutPostTransactionDispositionService disposition =
                    new CheckoutPostTransactionDispositionService(
                            new CheckoutSqlServerUniqueRecoveryDispatcher(replay), replay);
            CheckoutAtomicSubmitService submit = (principal, original) -> {
                submits++;
                if (principal != OWNER || original != REQUEST)
                    throw new AssertionError("submit must retain principal and original request");
                if (work == Work.UNIQUE_FAILURE)
                    throw new IllegalStateException("insert rejected",
                            new SQLException(UNIQUE_MESSAGE, "23000", 2601));
                if (work == Work.OTHER_FAILURE) throw new IllegalArgumentException("bad request");
                return new CheckoutAtomicSubmitService.Result(CheckoutAtomicSubmitService.Outcome.CREATED, ORDER);
            };
            CheckoutProgrammaticTransactionSupervisor supervisor =
                    new CheckoutProgrammaticTransactionSupervisor(
                            () -> { begins++; return this; }, submit, disposition,
                            () -> {
                                gates++;
                                if (gates > 1 && blockAfterRollback)
                                    throw new IllegalStateException("transaction context still bound");
                            });
            return supervisor.submitOnce(OWNER, REQUEST);
        }
    }

    private static void verify(Scenario scenario, Code expected, int rollbacks,
                               int reads, int gates, int statuses) {
        Outcome actual = scenario.run();
        if (actual.code() != expected || actual.order() !=
                (expected == Code.REPLAY_EXISTING_AFTER_FAILURE ? ORDER : null)
                || actual.mayRetryInsertAutomatically())
            throw new AssertionError("incorrect disposition: expected=" + expected + " actual=" + actual);
        if (scenario.begins != 1 || scenario.submits != 1 || scenario.commits != 0
                || scenario.rollbacks != rollbacks || scenario.recoveryReads != reads
                || scenario.gates != gates || scenario.statusReads != statuses)
            throw new AssertionError("incorrect boundary trace: begins=" + scenario.begins
                    + " submits=" + scenario.submits + " commits=" + scenario.commits
                    + " rollbacks=" + scenario.rollbacks + " reads=" + scenario.recoveryReads
                    + " gates=" + scenario.gates + " completionReads=" + scenario.statusReads);
    }

    @Test void completedAtEntryDoesNotProveRollbackAfterWorkFailure() {
        // Even if the separate outside-TX gate passes, a completed status
        // cannot be treated as evidence this supervisor performed ROLLBACK.
        verify(new Scenario(Work.UNIQUE_FAILURE, true, Read.NORMAL, Rollback.SUCCESS, false),
                Code.ROLLBACK_UNCONFIRMED_NO_RETRY, 0, 0, 1, 1);
        verify(new Scenario(Work.OTHER_FAILURE, true, Read.NORMAL, Rollback.SUCCESS, false),
                Code.ROLLBACK_UNCONFIRMED_NO_RETRY, 0, 0, 1, 1);
    }

    @Test void completedOnlyAfterObservedRollbackMayEnterVerifiedRecovery() {
        verify(new Scenario(Work.UNIQUE_FAILURE, false, Read.NORMAL, Rollback.SUCCESS, false),
                Code.REPLAY_EXISTING_AFTER_FAILURE, 1, 1, 2, 2);
        verify(new Scenario(Work.OTHER_FAILURE, false, Read.NORMAL, Rollback.SUCCESS, false),
                Code.PRE_COMMIT_FAILURE_NO_RETRY, 1, 0, 2, 2);
        verify(new Scenario(Work.UNIQUE_FAILURE, false, Read.NORMAL, Rollback.INCOMPLETE, false),
                Code.ROLLBACK_UNCONFIRMED_NO_RETRY, 1, 0, 1, 2);
        verify(new Scenario(Work.UNIQUE_FAILURE, false, Read.NORMAL, Rollback.THROW, false),
                Code.ROLLBACK_UNCONFIRMED_NO_RETRY, 1, 0, 1, 1);
        verify(new Scenario(Work.UNIQUE_FAILURE, false, Read.THROW_BEFORE, Rollback.SUCCESS, false),
                Code.ROLLBACK_UNCONFIRMED_NO_RETRY, 0, 0, 1, 1);
        verify(new Scenario(Work.UNIQUE_FAILURE, false, Read.THROW_AFTER, Rollback.SUCCESS, false),
                Code.ROLLBACK_UNCONFIRMED_NO_RETRY, 1, 0, 1, 2);
        verify(new Scenario(Work.UNIQUE_FAILURE, false, Read.NORMAL, Rollback.SUCCESS, true),
                Code.ROLLBACK_UNCONFIRMED_NO_RETRY, 1, 0, 2, 2);
    }

    @Test void rollbackOnlyPathKeepsItsNoCommitBehavior() {
        verify(new Scenario(Work.ROLLBACK_ONLY, false, Read.NORMAL, Rollback.SUCCESS, false),
                Code.PRE_COMMIT_FAILURE_NO_RETRY, 1, 0, 2, 3);
        verify(new Scenario(Work.ROLLBACK_ONLY, false, Read.NORMAL, Rollback.INCOMPLETE, false),
                Code.ROLLBACK_UNCONFIRMED_NO_RETRY, 1, 0, 1, 3);
        verify(new Scenario(Work.ROLLBACK_ONLY, true, Read.NORMAL, Rollback.SUCCESS, false),
                Code.COMMIT_COMPLETION_UNCONFIRMED_NO_RETRY, 0, 0, 1, 1);
    }
}
