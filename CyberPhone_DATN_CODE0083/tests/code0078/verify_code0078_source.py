#!/usr/bin/env python3
"""CODE0078 static contract checks only (NOT proof of Spring/SQL behavior)."""
from pathlib import Path
import re
root=Path(__file__).resolve().parents[2]
backend=root/'backend/src/main/java/cyberphone/com'
checks=0

def ok(condition,label):
    global checks
    if not condition:raise AssertionError(label)
    checks+=1
    print('PASS',label)

p=backend/'order/restController/S3PosPendingRestController.java'
w=backend/'warehouse/restController/S3WarehouseG3PendingRestController.java'
s=p.read_text();t=w.read_text()
for no,src,method,path in [
    (37,s,'PostMapping','/api/v1/pos/orders'),
    (45,t,'PostMapping','/api/v1/warehouse/orders/{orderId}/assign-imei'),
    (50,t,'PostMapping','/api/v1/warehouse/receipts/{id}/confirm'),
    (52,t,'PutMapping','/api/v1/warehouse/receipts/{id}/items/{itemId}/imeis'),
    (53,t,'PostMapping','/api/v1/warehouse/receipts/{id}/void'),
]:
    ok(f'@{method}("{path}")' in src,f'#{no} correct method and path')
ok('pos.create(actor,input)' in s,'POS delegates to transactional service')
for call in ['assignImeis(actor,orderId,input)','confirm(actor,id)','bindImeis(actor,id,itemId,input)','voidConfirmed(actor,id,input)']:
    ok(call in t,'warehouse controller delegates '+call)
ok('"ADMIN","MANAGER","SALES"' in s,'POS role gate')
ok('"ADMIN","MANAGER","WAREHOUSE"' in t,'Warehouse role gate')
ok('"ADMIN","MANAGER"' in t,'void manager-only gate')
ok('SERVICE_UNAVAILABLE' not in s+t,'no unconditional 503 placeholder controller')
q=(backend/'order/service/S3PosOrderService.java').read_text()
z=(backend/'warehouse/service/S3WarehouseTransitionService.java').read_text()
for flag,source in [('pos-writes-enabled:false',q),('stock-transitions-enabled:false',z)]:
    ok(flag in source,'default OFF '+flag)
for method in ['public PosResult create','public Result bindImeis','public Result confirm','public Result voidConfirmed','public Result assignImeis']:
    ok('@Transactional\n    '+method in (q+z),'transaction boundary '+method)
for a in ['isJoinedToTransaction()','LockModeType.PESSIMISTIC_WRITE','em.flush()','S3InventoryWritePolicy.balance']:
    ok(a in q and a in z,'both writers have '+a)
ok('setPaymentMethod("CASH")' in q,'POS cash only')
ok('getSalePrice()' in q and 'getPrice()' in q,'POS uses server prices')
ok('setPaymentStatus("PAID")' in q and 'setConfirmedBy(actor)' in q,'POS cash payment ledger')
ok('!"IN_STOCK".equals(unit.getStatus())' in q,'POS requires available IMEI')
ok('!"RECEIVING".equals(unit.getStatus())' in z,'receipt binding verifies staged unit')
ok('"CONFIRMED".equals(link.getLinkStatus())' in z,'void verifies confirmed links')
ok('"ACTIVE".equals(line.getReservationStatus())' in z,'assign requires reserved item')
ok('voidConfirmed(actor,id,input)' in t and '"ADMIN","MANAGER"' in t,'void role and reason contract')
seq=(backend/'common/service/S2IdSequence.java').read_text()
for name in ['Seq_DeviceUnit_Id','Seq_StockReceiptDevice_Id','Seq_PaymentTransaction_Id']:
    ok(name in seq,'id sequence mapped '+name)
    for script in ['00_SETUP_ALL_DEV.sql','00_SETUP_ALL_TEST.sql','07_CODE0078_STOCK_POS_SEQUENCES_DEV.sql','07_CODE0078_STOCK_POS_SEQUENCES_TEST.sql']:
        ok(name in (root/'database/sqlserver'/script).read_text(),script+' contains '+name)
for fname,dbname in [('07_CODE0078_STOCK_POS_SEQUENCES_DEV.sql','Cyberphone_DATN'),('07_CODE0078_STOCK_POS_SEQUENCES_TEST.sql','Cyberphone_DATN_TEST')]:
    sql=(root/'database/sqlserver'/fname).read_text()
    ok(f"DB_NAME() <> N'{dbname}'" in sql,'migration checks target '+dbname)
    ok(not re.search(r'\b(DROP|DELETE|TRUNCATE)\b',re.sub(r'--[^\n]*','',sql),re.I),'migration has no destructive SQL '+fname)
sec=(backend/'config/HttpSecurityBoundaryConfiguration.java').read_text()
ok('.csrf(csrf -> csrf.csrfTokenRepository(' in sec,'Spring CSRF enabled')
ok('"/api/v1/pos/orders"' in sec,'POS security route matches')
ok('"/api/v1/warehouse/orders/*/assign-imei"' in sec,'warehouse security route matches')
ok('"/api/v1/warehouse/receipts/*/items/*/imeis"' in sec,'nested warehouse route matches')
ok('.anyRequest().denyAll()' in sec,'fallback deny all')
print('CODE0078_SOURCE_CHECKS',checks,'PASS_STATIC_ONLY')
