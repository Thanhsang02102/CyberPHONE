package cyberphone.com.order;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.SQLException;
import cyberphone.com.order.service.CheckoutSqlServerDuplicateKeyPolicy;
public class CheckoutSqlServerDuplicateKeyPolicyTest {
    @Test void requestKeyRequiresExactUniqueIndex() {
        String exact="Cannot insert duplicate key row in object 'dbo.SalesOrder' with unique index 'UX_SalesOrder_request_key'.";
        String other="Cannot insert duplicate key row in object 'dbo.SalesOrder' with unique index 'UX_SalesOrder_order_code'.";
        assertEquals(CheckoutSqlServerDuplicateKeyPolicy.Kind.VERIFIED_ORDER_REQUEST_KEY,
                CheckoutSqlServerDuplicateKeyPolicy.classify(new SQLException(exact,"23000",2601)));
        assertEquals(CheckoutSqlServerDuplicateKeyPolicy.Kind.OTHER_UNIQUE,
                CheckoutSqlServerDuplicateKeyPolicy.classify(new SQLException(other,"23000",2601)));
    }
}
