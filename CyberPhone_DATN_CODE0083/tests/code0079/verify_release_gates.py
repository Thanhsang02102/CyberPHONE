#!/usr/bin/env python3
"""CODE0079 static fail-closed gate: does not contact HTTP/SQL."""
from pathlib import Path
import re,sys,json
root=Path(__file__).resolve().parents[2]
check=[]
def require(ok,label):check.append((label, bool(ok)))
config=(root/'backend/src/main/resources/application.properties').read_text()
security=(root/'backend/src/main/java/cyberphone/com/config/HttpSecurityBoundaryConfiguration.java').read_text()
java=root/'backend/src/main/java/cyberphone/com'
for name in ('pos-writes-enabled','stock-transitions-enabled','warehouse-writes-enabled','order-confirm-enabled'):
    texts='\n'.join(p.read_text() for p in java.rglob('*.java') if p.name.endswith('Service.java'))
    require(f'cyberphone.sprint3.{name}:false' in texts,f'{name} defaults OFF in service')
require('spring.jpa.hibernate.ddl-auto=validate' in config,'Hibernate validate only')
require('spring.jpa.open-in-view=false' in config,'No JPA open-in-view')
require('spring.sql.init.mode=never' in config,'No implicit SQL init')
require('.anyRequest().denyAll()' in security,'Spring Security deny-all fallback')
require('CookieCsrfTokenRepository.withHttpOnlyFalse()' in security,'CSRF filter enabled')
for entry in ('/api/v1/me/cart/items/*','/api/v1/me/cart/items/{variantId}'):
    require(entry not in security,f'Cart writer stays blocked: {entry}')
require('httpReady:0' not in (root/'frontend/src/core/sprint3Contract.js').read_text(), 'S3 registry does not conflate source with runtime')
status='PASS' if all(ok for _,ok in check) else 'FAIL'
print(json.dumps({'status':status,'checks':len(check),'passed':sum(ok for _,ok in check),
                  'results':[{'test':name,'ok':ok} for name,ok in check],
                  'kind':'static only; not transaction or security runtime evidence'},indent=2))
if status!='PASS':sys.exit(1)
