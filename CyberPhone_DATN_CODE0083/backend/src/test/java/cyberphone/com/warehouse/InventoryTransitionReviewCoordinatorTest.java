package cyberphone.com.warehouse;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.warehouse.dto.InventoryLockedContext;
import cyberphone.com.warehouse.service.*;

/** CODE0041 source for future JUnit runtime, independent of test-only stub internals. */
public class InventoryTransitionReviewCoordinatorTest {
    @Test void invalidIdRejectedBeforeAnyLockOrRepositoryAccess() {
        var service = new InventoryTransitionReviewCoordinator(
                id -> { throw new AssertionError("no lock on invalid input"); },
                (id,op) -> { throw new AssertionError("no query on invalid input"); });
        assertThrows(IllegalArgumentException.class, () -> service.inspectWithinCallerTransaction(
                0,InventoryReservationTransitionPolicy.Operation.CONSUME));
    }
    @Test void inconsistentSkuImeiCannotBecomeLockedContext() {
        var snap=new InventoryReservationTransitionPolicy.Snapshot(7,9,"IPHONE",1,
                "ACTIVE","ASSIGNED",30L,10,2);
        var wrong=new InventoryLockedContext.DeviceFacts(30L,10L,"123456789012345","ALLOCATED","NEW");
        assertThrows(IllegalStateException.class, () -> new InventoryLockedContext(5,snap,0,wrong));
    }
    @Test void missingImeiRejectsContext() {
        var snap=new InventoryReservationTransitionPolicy.Snapshot(7,9,"IPHONE",1,
                "ACTIVE","ASSIGNED",30L,10,2);
        assertThrows(IllegalStateException.class, () -> new InventoryLockedContext(5,snap,0,null));
    }
}
