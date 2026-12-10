package cyberphone.com.order.service;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.order.dto.*;
import cyberphone.com.order.service.impl.CheckoutReplayServiceImpl;
import cyberphone.com.security.integration.AccessRequestGate;
/** Unexecuted JUnit source pending owner Maven/Spring runtime verification. */
class CheckoutReplayServiceTest {
    private final AccessRequestGate.Principal principal=new AccessRequestGate.Principal(42,UUID.randomUUID());
    private CheckoutWireRequest request(String payment) {
        return new CheckoutWireRequest("ABCDEFGHIJKLMNOP",new CheckoutIntent("PICKUP",payment,
                "Lê Bình","0912345678",null,null,null,"VND",List.of(new CheckoutIntentLine(9,1))));
    }
    @Test void absentDoesNotAuthorizeCreate() {
        var service=new CheckoutReplayServiceImpl((owner,key)->Optional.empty());
        assertEquals(CheckoutReplayService.Decision.NO_EXISTING_ORDER,service.inspect(principal,request("COD")).decision());
    }
    @Test void sameRequestReplaysDifferentHashConflicts() {
        var original=request("COD");
        var row=new CheckoutReplayService.StoredOrder(77,42,
                CheckoutIdempotencyPolicy.scopedKey(42,original.idempotencyKey()),
                CheckoutFingerprintPolicy.sha256(original.intent()),
                new CheckoutReplayData(77,"CP-77","PENDING","UNPAID","PENDING"));
        var service=new CheckoutReplayServiceImpl((owner,key)->Optional.of(row));
        assertEquals(CheckoutReplayService.Decision.REPLAY_SAME_REQUEST,service.inspect(principal,original).decision());
        var conflict=service.inspect(principal,request("QR"));
        assertEquals(CheckoutReplayService.Decision.KEY_REUSE_CONFLICT,conflict.decision());
        assertNull(conflict.order());
    }
    @Test void failClosedOnCrossOwner() {
        var original=request("COD");
        var row=new CheckoutReplayService.StoredOrder(77,43,
                CheckoutIdempotencyPolicy.scopedKey(43,original.idempotencyKey()),
                CheckoutFingerprintPolicy.sha256(original.intent()),
                new CheckoutReplayData(77,"CP-77","PENDING","UNPAID","PENDING"));
        var service=new CheckoutReplayServiceImpl((owner,key)->Optional.of(row));
        assertThrows(IllegalStateException.class,()->service.inspect(principal,original));
    }
}
