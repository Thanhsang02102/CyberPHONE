package cyberphone.com.order.service;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import cyberphone.com.order.dto.*;
import cyberphone.com.order.service.CheckoutProgrammaticTransactionSupervisor.Code;
import cyberphone.com.order.service.CheckoutProgrammaticTransactionSupervisor.TransactionBoundary;
import cyberphone.com.security.integration.AccessRequestGate;

/** Pure Java failpoints. Checks also run from the offline runner without a JUnit engine. */
class CheckoutAfterCommitObservationTest {
    enum Observation { COMPLETE, INCOMPLETE, UNREADABLE, FATAL }

    static final class Fixture implements TransactionBoundary.Scope {
        final Observation observation;
        int begins, submits, commits, inspections, gates;
        final AssertionError fatal = new AssertionError("fatal status failure");

        Fixture(Observation observation) { this.observation = observation; }

        public void commit() { commits++; }
        public void rollback() { throw new AssertionError("unexpected rollback"); }
        public boolean isCompleted() {
            inspections++;
            if (commits == 0) return false;
            return switch (observation) {
                case COMPLETE -> true;
                case INCOMPLETE -> false;
                case UNREADABLE -> throw new IllegalStateException("cannot inspect after returned commit");
                case FATAL -> throw fatal;
            };
        }

        void run(CheckoutAtomicSubmitService.Outcome work) {
            var order = new CheckoutReplayData(42, "CP-42", "PENDING", "UNPAID", "NOT_STARTED");
            var owner = new AccessRequestGate.Principal(96, UUID.fromString("a0910000-0000-0000-0000-000000000002"));
            var wire = new CheckoutWireRequest("CODE0060REPLAYKEY9", new CheckoutIntent("DELIVERY", "COD",
                    "Buyer", "0912345678", "Address", null, null, "VND", List.of(new CheckoutIntentLine(12, 1))));
            CheckoutPostRollbackRecoveryService recovery = (principal, original, failure) -> {
                throw new AssertionError("unexpected recovery lookup");
            };
            var disposition = new CheckoutPostTransactionDispositionService(
                    new CheckoutSqlServerUniqueRecoveryDispatcher(recovery), recovery);
            var supervisor = new CheckoutProgrammaticTransactionSupervisor(() -> { begins++; return this; },
                    (principal, original) -> { submits++; return new CheckoutAtomicSubmitService.Result(work, order); },
                    disposition, () -> gates++);
            boolean complete = observation == Observation.COMPLETE;
            try {
                var result = supervisor.submitOnce(owner, wire);
                if (observation == Observation.FATAL) throw new AssertionError("fatal swallowed");
                Code expected = Code.COMMIT_COMPLETION_UNCONFIRMED_NO_RETRY;
                if (complete) expected = work == CheckoutAtomicSubmitService.Outcome.CREATED
                        ? Code.CREATED : Code.REPLAYED_IN_TRANSACTION;
                if (result.code() != expected || result.order() != (complete ? order : null)
                        || result.mayRetryInsertAutomatically()) throw new AssertionError("incorrect post-commit outcome");
            } catch (AssertionError error) {
                if (observation != Observation.FATAL || error != fatal) throw error;
            }
            if (begins != 1 || submits != 1 || commits != 1 || inspections != 2 || gates != (complete ? 2 : 1))
                throw new AssertionError("unexpected transaction calls");
        }
    }

    @Test void createdPath() { exercise(CheckoutAtomicSubmitService.Outcome.CREATED); }
    @Test void replayPath() { exercise(CheckoutAtomicSubmitService.Outcome.REPLAYED); }

    private void exercise(CheckoutAtomicSubmitService.Outcome work) {
        for (Observation observation : List.of(Observation.UNREADABLE, Observation.INCOMPLETE,
                Observation.COMPLETE, Observation.FATAL)) {
            new Fixture(observation).run(work);
            System.out.println("PASS " + work + " " + observation);
        }
    }
}
