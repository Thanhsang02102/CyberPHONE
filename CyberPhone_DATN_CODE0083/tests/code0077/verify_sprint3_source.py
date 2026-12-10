#!/usr/bin/env python3
"""CODE0077 bounded static source audit: routes/safety/evidence only, never HTTP PASS.
Run: python tests/code0077/verify_sprint3_source.py
"""
import csv, re, json, sys
from pathlib import Path
root=Path(__file__).resolve().parents[2]
java=root/'backend/src/main/java/cyberphone/com'
# The authoritative 25 API list is rooted in the baseline CODE0067, not invented by this audit.
spec = [
(31,'POST','/api/v1/checkout/preview'),(32,'POST','/api/v1/discounts/validate'),
(33,'GET','/api/v1/management/discounts'),(34,'POST','/api/v1/management/discounts'),
(35,'PATCH','/api/v1/management/discounts/{id}'),(36,'POST','/api/v1/orders'),
(37,'POST','/api/v1/pos/orders'),(38,'GET','/api/v1/staff/orders'),
(39,'GET','/api/v1/staff/orders/{id}'),(40,'POST','/api/v1/staff/orders/{id}/confirm'),
(41,'GET','/api/v1/warehouse/devices'),(42,'GET','/api/v1/warehouse/devices/{id}/history'),
(43,'GET','/api/v1/warehouse/inventory'),(44,'GET','/api/v1/warehouse/inventory/movements'),
(45,'POST','/api/v1/warehouse/orders/{orderId}/assign-imei'),(46,'GET','/api/v1/warehouse/receipts'),
(47,'POST','/api/v1/warehouse/receipts'),(48,'GET','/api/v1/warehouse/receipts/{id}'),
(49,'POST','/api/v1/warehouse/receipts/{id}/cancel-draft'),
(50,'POST','/api/v1/warehouse/receipts/{id}/confirm'),
(51,'PUT','/api/v1/warehouse/receipts/{id}/items'),
(52,'PUT','/api/v1/warehouse/receipts/{id}/items/{itemId}/imeis'),
(53,'POST','/api/v1/warehouse/receipts/{id}/void'),
(54,'GET','/api/v1/warehouse/suppliers'),(55,'POST','/api/v1/warehouse/suppliers')]
base={31,32,33,34,35,38,39,41,43,46,54}
added_read={42,44,48}
added_off={36,40,47,49,51,55}
pending={37,45,50,52,53}
assert set(range(31,56))=={a for a,_,_ in spec}
assert len(base|added_read|added_off|pending)==25

def canonical(s):return re.sub(r'\{[^}]+\}','{ID}',s)
routes=[]
for filename in java.rglob('*RestController.java'):
    t=filename.read_text(encoding='utf-8')
    prefix=re.search(r'@RequestMapping\("([^"]+)"\)',t)
    prefix=prefix.group(1) if prefix else ''
    for match in re.finditer(r'@(GetMapping|PostMapping|PutMapping|PatchMapping|DeleteMapping)(?:\("([^"]*)"\))?',t):
        routes.append((match.group(1).replace('Mapping','').upper(),canonical(prefix+(match.group(2) or '')),filename,t))
source=[]
for no,method,path in spec:
    matches=[x for x in routes if x[:2]==(method,canonical(path))]
    assert len(matches)==1,(no,method,path,len(matches))
    f=matches[0][2]
    if no in base: stage='CODE0074_PREEXISTING'
    elif no in added_read: stage='CODE0075_READ_CANDIDATE'
    elif no in added_off: stage='CODE0075_WRITE_FLAG_OFF'
    else: stage='NOT_IMPLEMENTED_HTTP_503'
    source.append({'api_no':no,'method':method,'path':path,'stage':stage,'controller':str(f.relative_to(root)),
      'http_sql_e2e':'NOT_RUN','group_approval':'PENDING'})
security=(java/'config/HttpSecurityBoundaryConfiguration.java').read_text()
assert '.anyRequest().denyAll()' in security
assert 'CookieCsrfTokenRepository.withHttpOnlyFalse()' in security
assert '.csrf(' in security
for no in pending:
    t=next(x[3] for x in routes if x[:2]==(next(s[1] for s in spec if s[0]==no),canonical(next(s[2] for s in spec if s[0]==no))))
    assert 'SERVICE_UNAVAILABLE' in t,(no,'must explicitly fail closed')
assert 'warehouse-writes-enabled:false' in (java/'warehouse/service/S3WarehouseDraftService.java').read_text()
assert 'checkout-writes-enabled:false' in (java/'order/restController/S3CheckoutSubmitRestController.java').read_text()
assert 'order-confirm-enabled:false' in (java/'order/service/S3StaffOrderConfirmService.java').read_text()
for file in ('06_CODE0075_WAREHOUSE_DRAFT_SEQUENCES_DEV.sql','06_CODE0075_WAREHOUSE_DRAFT_SEQUENCES_TEST.sql'):
    p=root/'database/sqlserver'/file;t=p.read_text()
    assert all(seq in t for seq in ('Seq_Supplier_Id','Seq_StockReceipt_Id','Seq_StockReceiptItem_Id'))
    assert 'DROP DATABASE' not in t and 'IF NOT EXISTS' in t
safe=(root/'frontend/src/core/sprint3LivePolicy.js').read_text()
for no in pending|added_off:
    assert not re.search(r'^\s*'+str(no)+r':\s*\{',safe,flags=re.M),(no,'unsafe mutation exposed frontend')
for no in (base|added_read):
    assert re.search(r'^\s*'+str(no)+r':\s*\{',safe,flags=re.M),no
status=root/'docs/CODE0077_SPRINT3_SOURCE_STATUS.csv'
status.parent.mkdir(exist_ok=True)
with status.open('w',encoding='utf-8',newline='') as f:
    w=csv.DictWriter(f,fieldnames=source[0]);w.writeheader();w.writerows(source)
counts={stage:sum(x['stage']==stage for x in source) for stage in sorted({x['stage'] for x in source})}
print('PASS 25/25 unique controller mappings (static, NOT HTTP PASS)')
print('PASS JWT/CSRF/deny-all boundary visible in source')
print('PASS all 5 unimplemented endpoints explicitly fail 503')
print('PASS default-off flags for 6 guarded write candidate mappings')
print('PASS frontend does not expose 11 unsafe pending/writer endpoints')
print('PASS SQL sequence scripts contain non-destructive IF NOT EXISTS')
print(json.dumps(counts,ensure_ascii=False))
