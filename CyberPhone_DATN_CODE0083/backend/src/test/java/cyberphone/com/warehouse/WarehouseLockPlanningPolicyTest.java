package cyberphone.com.warehouse;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.warehouse.service.WarehouseBatchLockPlanPolicy;
import cyberphone.com.warehouse.service.CrossWorkflowLockCyclePolicy;

/** Intended for real JUnit later; observed tests in CODE0043 run standalone JDK probes. */
public class WarehouseLockPlanningPolicyTest {
    @Test void batchPlanSortsEachLockPhaseButNeverAuthorizesWarehouseWrite() {
        var p=WarehouseBatchLockPlanPolicy.reviewPlan(List.of(
            new WarehouseBatchLockPlanPolicy.Line(90, 10, 300L),
            new WarehouseBatchLockPlanPolicy.Line(20, 10, 100L),
            new WarehouseBatchLockPlanPolicy.Line(50, 5, null)));
        assertEquals(List.of(20L, 50L, 90L),p.orderItemIds());
        assertEquals(List.of(5L, 10L),p.variantIds());
        assertEquals(List.of(100L, 300L),p.deviceUnitIds());
        assertFalse(p.approvedForWrite());
    }
    @Test void refusesDuplicateOrderItemAndDevice() {
        assertThrows(IllegalArgumentException.class,()->WarehouseBatchLockPlanPolicy.reviewPlan(List.of(
            new WarehouseBatchLockPlanPolicy.Line(1, 5, 7L),
            new WarehouseBatchLockPlanPolicy.Line(1, 6, 8L))));
        assertThrows(IllegalArgumentException.class,()->WarehouseBatchLockPlanPolicy.reviewPlan(List.of(
            new WarehouseBatchLockPlanPolicy.Line(1, 5, 7L),
            new WarehouseBatchLockPlanPolicy.Line(2, 6, 7L))));
    }
    @Test void flagsPotentialCatalogToStockLockInversion() {
        var checkout=new CrossWorkflowLockCyclePolicy.Workflow("checkout",List.of(
            new CrossWorkflowLockCyclePolicy.Step(CrossWorkflowLockCyclePolicy.Resource.INVENTORY_BALANCE,
                CrossWorkflowLockCyclePolicy.Mode.PESSIMISTIC_WRITE),
            new CrossWorkflowLockCyclePolicy.Step(CrossWorkflowLockCyclePolicy.Resource.PRODUCT_VARIANT,
                CrossWorkflowLockCyclePolicy.Mode.PESSIMISTIC_READ)));
        var editor=new CrossWorkflowLockCyclePolicy.Workflow("hypothetical-editor",List.of(
            new CrossWorkflowLockCyclePolicy.Step(CrossWorkflowLockCyclePolicy.Resource.PRODUCT_VARIANT,
                CrossWorkflowLockCyclePolicy.Mode.PESSIMISTIC_WRITE),
            new CrossWorkflowLockCyclePolicy.Step(CrossWorkflowLockCyclePolicy.Resource.INVENTORY_BALANCE,
                CrossWorkflowLockCyclePolicy.Mode.PESSIMISTIC_WRITE)));
        var result=CrossWorkflowLockCyclePolicy.assess(List.of(checkout,editor));
        assertTrue(result.potentialCycle());
        assertFalse(result.approvedForWarehouseWrite());
    }
}
