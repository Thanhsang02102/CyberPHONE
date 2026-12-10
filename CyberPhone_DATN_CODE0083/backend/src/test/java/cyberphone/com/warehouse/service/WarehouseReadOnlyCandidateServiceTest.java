package cyberphone.com.warehouse.service;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import cyberphone.com.security.integration.AccessRequestGate;

/** No ORM/JUnit runtime; test-only direct JVM probe exercises the service. */
public class WarehouseReadOnlyCandidateServiceTest {
    private static int checks;
    private static final AccessRequestGate.Principal ACTOR=
            new AccessRequestGate.Principal(42L,UUID.fromString("00000000-0000-0000-0000-000000000042"));
    private static void yes(boolean b) {if(!b) throw new AssertionError("warehouse read candidate failed");checks++;}
    private static void deny(Runnable r) {
        try {r.run();} catch (RuntimeException expected){checks++;return;}
        throw new AssertionError("unsafe warehouse read accepted");
    }
    private static final class FakeSource implements WarehouseReadOnlyCandidateService.Source {
        int reads=0; int page=-1;int size=-1;
        @Override public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.SupplierRow> suppliers(int p,int s){
            reads++;page=p;size=s;
            return new WarehouseReadOnlyCandidateService.Page<>(List.of(new WarehouseReadOnlyCandidateService.SupplierRow(1,"S1","Supplier","ACTIVE")),p+1,s,1);
        }
        @Override public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.ReceiptRow> receipts(int p,int s){
            reads++;return new WarehouseReadOnlyCandidateService.Page<>(List.of(new WarehouseReadOnlyCandidateService.ReceiptRow(2,"R1",1,"DRAFT")),p+1,s,1);
        }
        @Override public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.DeviceRow> devices(int p,int s){
            reads++;return new WarehouseReadOnlyCandidateService.Page<>(List.of(new WarehouseReadOnlyCandidateService.DeviceRow(3,4,"123456789012345","AVAILABLE")),p+1,s,1);
        }
        @Override public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.InventoryRow> inventory(int p,int s){
            reads++;return new WarehouseReadOnlyCandidateService.Page<>(List.of(new WarehouseReadOnlyCandidateService.InventoryRow(4,10,3,7,"SKU-4","Variant 4")),p+1,s,1);
        }
    }
    @Test public void accessAndPages() {
        FakeSource db=new FakeSource();int[] auth={0};
        var svc=new WarehouseReadOnlyCandidateService(principal->{auth[0]++;},db);
        var suppliers=svc.suppliers(ACTOR,2,10);
        yes(suppliers.rows().getFirst().id()==1 && db.page==1 && db.size==10);
        yes(svc.receipts(ACTOR,1,1).rows().getFirst().supplierId()==1);
        yes(svc.devices(ACTOR,1,1).rows().getFirst().variantId()==4);
        yes(svc.inventory(ACTOR,1,1).rows().getFirst().available()==7);
        yes(db.reads==4 && auth[0]==4);
        deny(()->svc.suppliers(null,1,10));yes(db.reads==4);
        deny(()->svc.suppliers(ACTOR,0,10));yes(db.reads==4);
        deny(()->svc.suppliers(ACTOR,1,51));yes(db.reads==4);
        deny(()->svc.suppliers(ACTOR,10001,1));yes(db.reads==4);
        var denied=new WarehouseReadOnlyCandidateService(principal->{throw new SecurityException("no current RBAC");},db);
        deny(()->denied.devices(ACTOR,1,5));yes(db.reads==4);
        deny(()->new WarehouseReadOnlyCandidateService(null,db));
        deny(()->new WarehouseReadOnlyCandidateService(principal->{},null));
        deny(()->new WarehouseReadOnlyCandidateService.Page<>(List.of("a","b"),1,1,2));
        deny(()->new WarehouseReadOnlyCandidateService.Page<>(List.of("a"),1,1,0));
    }
    public static int count(){return checks;}
}
