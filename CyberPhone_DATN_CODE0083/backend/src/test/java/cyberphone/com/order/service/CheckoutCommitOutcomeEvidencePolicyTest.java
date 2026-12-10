package cyberphone.com.order.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import cyberphone.com.order.dto.*;
import cyberphone.com.order.service.CheckoutCommitOutcomeEvidencePolicy.*;

/** Candidate JUnit source; framework runtime NOT_RUN until group integration. */
class CheckoutCommitOutcomeEvidencePolicyTest {
    private final CheckoutWireRequest req=new CheckoutWireRequest("0123456789ABCDEF",
        new CheckoutIntent("DELIVERY","COD","Person","0912345678","Address",null,null,"VND",
            List.of(new CheckoutIntentLine(21,1))));
    private Evidence observation(Boundary b,Signal s,Completion c,Reporter r) {
        return new Evidence(req.idempotencyKey(),b,s,c,r);
    }
    @Test void onlyPostCommitUncertaintyWithEndedTransactionAllowsRead() {
        for(Boundary b:Boundary.values())
          for(Signal s:Signal.values())
            for(Completion c:Completion.values())
              for(Reporter r:Reporter.values()) {
                var actual=CheckoutCommitOutcomeEvidencePolicy.review(req,observation(b,s,c,r));
                boolean expected=b==Boundary.COMMIT_CALL_ENTERED && c==Completion.TRANSACTION_ENDED
                  && r==Reporter.TRUSTED_OUTER_TRANSACTION_COORDINATOR
                  && (s==Signal.CONNECTION_LOST_DURING_COMMIT||s==Signal.COMMIT_RESPONSE_TIMEOUT);
                assertEquals(expected,actual.mayPerformOwnerScopedRead());
                assertFalse(actual.mayRetryInsertAutomatically());
              }
    }
    @Test void mismatchedKeyNeverReadsAndNeverLogsKey() {
        Evidence e=new Evidence("FEDCBA9876543210",Boundary.COMMIT_CALL_ENTERED,
            Signal.COMMIT_RESPONSE_TIMEOUT,Completion.TRANSACTION_ENDED,
            Reporter.TRUSTED_OUTER_TRANSACTION_COORDINATOR);
        assertEquals(Reason.REQUEST_KEY_MISMATCH,CheckoutCommitOutcomeEvidencePolicy.review(req,e).reason());
        assertFalse(e.toString().contains("FEDCBA9876543210"));
    }
    @Test void rejectsNullOrUnverifiedEvidence() {
        assertThrows(NullPointerException.class,()->CheckoutCommitOutcomeEvidencePolicy.review(req,null));
        assertFalse(CheckoutCommitOutcomeEvidencePolicy.review(req,observation(
              Boundary.BEFORE_COMMIT,Signal.BUSINESS_EXCEPTION,Completion.TRANSACTION_ENDED,
              Reporter.UNVERIFIED_OR_EXTERNAL)).mayPerformOwnerScopedRead());
    }
}
