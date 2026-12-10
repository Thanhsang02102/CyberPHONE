package cyberphone.com.order.service;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import cyberphone.com.order.dto.CheckoutIntent;
import cyberphone.com.order.dto.CheckoutIntentLine;
import cyberphone.com.order.dto.CheckoutWireRequest;
import cyberphone.com.security.integration.AccessRequestGate;

/**
 * CODE0062: a real request-key duplicate alongside a separate SQL failure is
 * mixed evidence, not a safe verified-only duplicate. Never authorize replay.
 * Direct-JVM offline probe invokes these @Test methods; it is NOT JUnit runtime.
 */
class CheckoutMixedJdbcDiagnosticFailClosedTest {
    private static final String REQUEST_INDEX_2601 =
            "Cannot insert duplicate key row in object 'dbo.SalesOrder' with unique index "
                    + "'UX_SalesOrder_request_key'. The duplicate key value is (value).";
    private static final String REQUEST_CONSTRAINT_2627 =
            "Violation of UNIQUE KEY constraint 'UX_SalesOrder_request_key'. Cannot insert "
                    + "duplicate key in object 'dbo.SalesOrder'. The duplicate key value is (value).";
    private static final String OTHER_INDEX_2601 =
            "Cannot insert duplicate key row in object 'dbo.SalesOrder' with unique index "
                    + "'UX_SalesOrder_order_code'. The duplicate key value is (UX_SalesOrder_request_key).";
    private static final CheckoutSqlServerDuplicateKeyPolicy.Kind VERIFIED =
            CheckoutSqlServerDuplicateKeyPolicy.Kind.VERIFIED_ORDER_REQUEST_KEY;
    private static final CheckoutSqlServerDuplicateKeyPolicy.Kind OTHER =
            CheckoutSqlServerDuplicateKeyPolicy.Kind.OTHER_UNIQUE;
    private static final CheckoutSqlServerDuplicateKeyPolicy.Kind UNKNOWN =
            CheckoutSqlServerDuplicateKeyPolicy.Kind.NOT_VERIFIED;
    private static int checked;

    private static SQLException sql(String message, int code) {
        return new SQLException(message, "23000", code);
    }

    private static void expect(String label, Throwable failure,
            CheckoutSqlServerDuplicateKeyPolicy.Kind wanted) {
        CheckoutSqlServerDuplicateKeyPolicy.Kind actual =
                CheckoutSqlServerDuplicateKeyPolicy.classify(failure);
        if (actual != wanted)
            throw new AssertionError(label + ": expected=" + wanted + " actual=" + actual);
        checked++;
    }

    @Test void strictPositiveAndSingleFaultCases() {
        expect("2601 exact request key", sql(REQUEST_INDEX_2601, 2601), VERIFIED);
        expect("2627 exact request key", sql(REQUEST_CONSTRAINT_2627, 2627), VERIFIED);
        expect("other index", sql(OTHER_INDEX_2601, 2601), OTHER);
        expect("deadlock alone", sql("deadlock", 1205), UNKNOWN);
        expect("SQL foreign-key alone", sql("foreign key", 547), UNKNOWN);
        expect("request key text only in user-controlled value", sql(OTHER_INDEX_2601, 2627), OTHER);
        expect("null throwable", null, UNKNOWN);
    }

    @Test void mixedSqlChainRejectsRecoveryEvenWithVerifiedDuplicate() {
        SQLException head = sql(REQUEST_INDEX_2601, 2601);
        head.setNextException(sql("deadlock victim", 1205));
        expect("verified -> deadlock nextException", head, UNKNOWN);

        SQLException deadlockFirst = sql("deadlock victim", 1205);
        deadlockFirst.setNextException(sql(REQUEST_CONSTRAINT_2627, 2627));
        expect("deadlock -> verified nextException", deadlockFirst, UNKNOWN);

        SQLException fk = sql("foreign-key violation", 547);
        SQLException verified = sql(REQUEST_INDEX_2601, 2601);
        verified.initCause(fk);
        expect("verified -> FK cause", verified, UNKNOWN);

        SQLException nested = sql("timeout of lock request", 1222);
        IllegalStateException wrapper = new IllegalStateException("jdbc nested failure", nested);
        nested.setNextException(sql(REQUEST_CONSTRAINT_2627, 2627));
        expect("wrapper -> SQL lock timeout -> verified", wrapper, UNKNOWN);

        SQLException many = sql(REQUEST_INDEX_2601, 2601);
        many.setNextException(sql(OTHER_INDEX_2601, 2601));
        expect("verified and other unique", many, OTHER);

        SQLException withOnlyGenericWrapper = sql("generic JDBC wrapper", 0);
        withOnlyGenericWrapper.setNextException(sql(REQUEST_INDEX_2601, 2601));
        expect("driver generic error-code zero wrapper", withOnlyGenericWrapper, VERIFIED);

        SQLException verifiedWithUnknownSqlState = new SQLException(
                REQUEST_INDEX_2601, "23000", 2601);
        verifiedWithUnknownSqlState.setNextException(new SQLException(
                "invalid object name", "42S02", 208));
        expect("verified -> invalid object name", verifiedWithUnknownSqlState, UNKNOWN);
    }

    @Test void dispatcherMustNotReadAfterMixedJdbcFailure() {
        AccessRequestGate.Principal owner = new AccessRequestGate.Principal(
                62, UUID.fromString("b0910000-0000-0000-0000-000000000062"));
        CheckoutWireRequest request = new CheckoutWireRequest("CODE0062MIXEDKEY9",
                new CheckoutIntent("DELIVERY", "COD", "Buyer", "0912345678", "Address",
                        null, null, "VND", List.of(new CheckoutIntentLine(12, 1))));
        final int[] reads = {0};
        CheckoutSqlServerUniqueRecoveryDispatcher dispatcher =
                new CheckoutSqlServerUniqueRecoveryDispatcher((principal, original, why) -> {
                    reads[0]++;
                    if (principal != owner || original != request ||
                            why != CheckoutPostRollbackPolicy.Failure.UNIQUE_REQUEST_KEY_ROLLED_BACK)
                        throw new AssertionError("incorrect ownership or recovery reason");
                    return new CheckoutPostRollbackRecoveryService.Resolution(
                            CheckoutPostRollbackPolicy.Action.REJECT_KEY_REUSE, null);
                });
        SQLException mixed = sql(REQUEST_INDEX_2601, 2601);
        mixed.setNextException(sql("deadlock victim", 1205));
        if (dispatcher.resolveIfVerifiedAfterRollback(owner, request, mixed).isPresent() || reads[0] != 0)
            throw new AssertionError("mixed SQL failure must not start owner recovery read");
        checked++;

        if (dispatcher.resolveIfVerifiedAfterRollback(owner, request,
                sql(REQUEST_CONSTRAINT_2627, 2627)).isEmpty() || reads[0] != 1)
            throw new AssertionError("verified-only unique must preserve legacy opt-in behavior");
        checked++;
    }

    static int verifiedCaseCount() { return checked; }
}
