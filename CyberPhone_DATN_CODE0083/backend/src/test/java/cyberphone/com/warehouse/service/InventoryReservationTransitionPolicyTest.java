package cyberphone.com.warehouse.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import cyberphone.com.warehouse.service.InventoryReservationTransitionPolicy.*;

/** Pure policy tests; no SQL state transitions or actual IMEI allocation. */
class InventoryReservationTransitionPolicyTest {
    @Test void consumeAssignedSingleIphone() {
        var result=InventoryReservationTransitionPolicy.plan(
            new Snapshot(5,12,"IPHONE",1,"ACTIVE","ASSIGNED",33L,5,2),Operation.CONSUME);
        assertEquals("CONSUMED",result.nextReservationStatus());
        assertEquals(-1,result.onHandDelta());
        assertEquals(-1,result.reservedDelta());
        assertEquals(4,result.nextOnHand());
        assertEquals(1,result.nextReserved());
    }
    @Test void releasingUnassignedIphoneDoesNotDecreaseOnHand() {
        var result=InventoryReservationTransitionPolicy.plan(
            new Snapshot(5,12,"IPHONE",1,"ACTIVE","NOT_ASSIGNED",null,5,2),Operation.RELEASE);
        assertEquals("RELEASED",result.nextReservationStatus());
        assertEquals(5,result.nextOnHand());
        assertEquals(1,result.nextReserved());
    }
    @Test void cannotConsumeUnassignedImeiOrReleaseAssignedImei() {
        assertThrows(IllegalStateException.class,()->InventoryReservationTransitionPolicy.plan(
            new Snapshot(5,12,"IPHONE",1,"ACTIVE","NOT_ASSIGNED",null,5,2),Operation.CONSUME));
        assertThrows(IllegalStateException.class,()->InventoryReservationTransitionPolicy.plan(
            new Snapshot(5,12,"IPHONE",1,"ACTIVE","ASSIGNED",33L,5,2),Operation.RELEASE));
    }
    @Test void cannotDoubleConsumeOrOverRelease() {
        assertThrows(IllegalStateException.class,()->InventoryReservationTransitionPolicy.plan(
            new Snapshot(5,12,"ACCESSORY",2,"CONSUMED","NOT_ASSIGNED",null,5,2),Operation.CONSUME));
        assertThrows(IllegalStateException.class,()->InventoryReservationTransitionPolicy.plan(
            new Snapshot(5,12,"ACCESSORY",3,"ACTIVE","NOT_ASSIGNED",null,5,2),Operation.RELEASE));
    }
}
