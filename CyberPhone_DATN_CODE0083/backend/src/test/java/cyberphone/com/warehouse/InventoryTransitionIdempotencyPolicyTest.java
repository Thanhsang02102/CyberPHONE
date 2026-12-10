package cyberphone.com.warehouse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.warehouse.service.InventoryTransitionIdempotencyPolicy;
import cyberphone.com.warehouse.service.InventoryReservationTransitionPolicy;
/** Actual JUnit runtime NOT_RUN; no SQL transaction proof. */
public class InventoryTransitionIdempotencyPolicyTest {
    @Test void stablePerOrderItemOperationEventKey() {
        assertEquals("INVRES:v1:42:CONSUME",InventoryTransitionIdempotencyPolicy.eventKey(42,InventoryReservationTransitionPolicy.Operation.CONSUME));
        assertEquals("INVRES:v1:42:RELEASE",InventoryTransitionIdempotencyPolicy.eventKey(42,InventoryReservationTransitionPolicy.Operation.RELEASE));
    }
}
