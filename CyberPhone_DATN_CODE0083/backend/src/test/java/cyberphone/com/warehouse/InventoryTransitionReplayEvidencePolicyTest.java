package cyberphone.com.warehouse;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.warehouse.service.InventoryTransitionReplayEvidencePolicy;
import cyberphone.com.warehouse.service.InventoryTransitionIdempotencyPolicy;
import cyberphone.com.warehouse.service.InventoryReservationTransitionPolicy;

/** CODE0040 candidate for real JUnit execution later; offline JDK probe runs separately. */
public class InventoryTransitionReplayEvidencePolicyTest {
    @Test void validIphoneConsumeReplay() {
        var snapshot = new InventoryReservationTransitionPolicy.Snapshot(8,44,"IPHONE",1,
                "CONSUMED","ASSIGNED",90L,4,0);
        var movement = new InventoryTransitionReplayEvidencePolicy.MovementEvidence(
                "INVRES:v1:8:CONSUME","CONSUME",8,44,90L,-1,-1);
        assertEquals(InventoryTransitionIdempotencyPolicy.Decision.ALREADY_APPLIED,
                InventoryTransitionReplayEvidencePolicy.decide(snapshot,
                        InventoryReservationTransitionPolicy.Operation.CONSUME,movement));
    }
    @Test void cannotReplayAgainstDifferentDevice() {
        var snapshot = new InventoryReservationTransitionPolicy.Snapshot(8,44,"IPHONE",1,
                "CONSUMED","ASSIGNED",90L,4,0);
        var movement = new InventoryTransitionReplayEvidencePolicy.MovementEvidence(
                "INVRES:v1:8:CONSUME","CONSUME",8,44,91L,-1,-1);
        assertEquals(InventoryTransitionIdempotencyPolicy.Decision.CONFLICT,
                InventoryTransitionReplayEvidencePolicy.decide(snapshot,
                        InventoryReservationTransitionPolicy.Operation.CONSUME,movement));
    }
    @Test void noExistingEventDoesNotAuthorizeTerminalReplay() {
        var terminal = new InventoryReservationTransitionPolicy.Snapshot(8,44,"ACCESSORY",2,
                "RELEASED","NOT_ASSIGNED",null,4,0);
        assertThrows(IllegalStateException.class, () ->
                InventoryTransitionReplayEvidencePolicy.decide(terminal,
                        InventoryReservationTransitionPolicy.Operation.RELEASE,null));
    }
}
