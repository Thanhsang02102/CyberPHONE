package cyberphone.com.order.service;

import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** JUnit SOURCE ONLY until actual Maven/JUnit runtime is available. */
class CheckoutCommitTransportSignalPolicyTest {
    @Test void acceptsNarrowJdbcTransportSignals() {
        assertEquals(CheckoutCommitTransportSignalPolicy.Signal.CONNECTION_DROPPED,
                CheckoutCommitTransportSignalPolicy.review(new SQLException("link","08S01",0)));
        assertEquals(CheckoutCommitTransportSignalPolicy.Signal.COMMIT_RESPONSE_TIMEOUT,
                CheckoutCommitTransportSignalPolicy.review(new SQLTimeoutException("wait","HYT00",0)));
    }
    @Test void rejectsMixedDuplicateAndNonJdbcExceptions() {
        SQLException mixed=new SQLException("network","08S01",0);
        mixed.setNextException(new SQLException("constraint", "23000",2601));
        assertEquals(CheckoutCommitTransportSignalPolicy.Signal.NOT_VERIFIED,
                CheckoutCommitTransportSignalPolicy.review(mixed));
        assertEquals(CheckoutCommitTransportSignalPolicy.Signal.NOT_VERIFIED,
                CheckoutCommitTransportSignalPolicy.review(new IllegalStateException("not a JDBC commit error")));
    }
}
