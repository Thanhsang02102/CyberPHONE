import cyberphone.com.security.integration.AccessRequestGate;
import cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateService;
import java.util.List;
import java.util.UUID;

/** Offline proof of warehouse page fail-closed behavior, NOT SQL/JPA integration. */
public final class WarehouseReadBoundaryProbe {
  static int pass=0, reads=0, permits=0;
  static void ok(boolean good){ pass++; if(!good)throw new AssertionError("contract mismatch "+pass); }
  static void denied(Runnable run){ pass++;try{run.run();throw new AssertionError("invalid accepted");}catch(IllegalArgumentException|IllegalStateException|SecurityException|NullPointerException expected){} }
  public static void main(String... args){
    AccessRequestGate.Principal user=new AccessRequestGate.Principal(42L,UUID.randomUUID());
    WarehouseReadOnlyCandidateService.Source source=new WarehouseReadOnlyCandidateService.Source(){
      public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.SupplierRow> suppliers(int page,int size){reads++;return new WarehouseReadOnlyCandidateService.Page<>(List.of(new WarehouseReadOnlyCandidateService.SupplierRow(1,"SUP","Supplier","ACTIVE")),page+1,size,1);}
      public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.ReceiptRow> receipts(int page,int size){reads++;return new WarehouseReadOnlyCandidateService.Page<>(List.of(new WarehouseReadOnlyCandidateService.ReceiptRow(1,"RCPT",1,"DRAFT")),page+1,size,1);}
      public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.DeviceRow> devices(int page,int size){reads++;return new WarehouseReadOnlyCandidateService.Page<>(List.of(new WarehouseReadOnlyCandidateService.DeviceRow(1,1,"123456789012345","AVAILABLE")),page+1,size,1);}
      public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.InventoryRow> inventory(int page,int size){reads++;return new WarehouseReadOnlyCandidateService.Page<>(List.of(new WarehouseReadOnlyCandidateService.InventoryRow(1,8,2,6,"SKU-1","Variant 1")),page+1,size,1);}
    };
    WarehouseReadOnlyCandidateService ok=new WarehouseReadOnlyCandidateService(p->{permits++;},source);
    WarehouseReadOnlyCandidateService deny=new WarehouseReadOnlyCandidateService(p->{throw new SecurityException("forbidden");},source);
    denied(()->deny.suppliers(user,1,20));ok(reads==0);
    denied(()->ok.suppliers(user,0,20));ok(reads==0);
    denied(()->ok.suppliers(user,1,51));ok(reads==0);
    denied(()->ok.suppliers(null,1,20));ok(reads==0);
    ok(ok.suppliers(user,1,20).rows().get(0).id()==1);
    ok(ok.receipts(user,1,20).rows().get(0).supplierId()==1);
    ok(ok.devices(user,1,20).rows().get(0).imei().length()==15);
    ok(ok.inventory(user,1,20).rows().get(0).available()==6);
    ok(reads==4);
    var wrongPage=new WarehouseReadOnlyCandidateService( p->{},new WarehouseReadOnlyCandidateService.Source(){
      public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.SupplierRow> suppliers(int page,int size){return new WarehouseReadOnlyCandidateService.Page<>(List.of(),page+2,size,0);}
      public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.ReceiptRow> receipts(int page,int size){throw new AssertionError();}
      public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.DeviceRow> devices(int page,int size){throw new AssertionError();}
      public WarehouseReadOnlyCandidateService.Page<WarehouseReadOnlyCandidateService.InventoryRow> inventory(int page,int size){throw new AssertionError();}
    });
    denied(()->wrongPage.suppliers(user,1,20));
    ok(permits==4);
    System.out.println("CODE0074_WAREHOUSE_READ_ASSERTIONS="+pass+" PASS");
  }
}
