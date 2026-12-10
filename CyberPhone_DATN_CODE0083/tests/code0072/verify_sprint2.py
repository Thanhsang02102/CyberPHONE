#!/usr/bin/env python3
"""Static Sprint 2 audit: verifies source structure only; not HTTP integration."""
from pathlib import Path
import re,sys,json
ROOT=Path(__file__).resolve().parents[2]
java=ROOT/'backend/src/main/java/cyberphone/com'
frontend=(ROOT/'frontend/src/core/sprint2Contract.js').read_text(encoding='utf-8')
api=[(method,'/api/v1'+path) for method,path in re.findall(r"\['(GET|POST|PUT|PATCH|DELETE)','([^']+)'",frontend)]
assert len(api)==30

def routes():
    result=[]
    for f in java.rglob('*RestController.java'):
        source=f.read_text()
        m=re.search(r'@RequestMapping\("(.*?)"\)',source)
        prefix=m.group(1) if m else ''
        for verb,path in re.findall(r'@(GetMapping|PostMapping|PutMapping|PatchMapping|DeleteMapping)\("(.*?)"\)',source):
            result.append((verb.replace('Mapping','').upper(),prefix+path,str(f.relative_to(java))))
    return result

def norm(s):return re.sub(r'\{[^}]+\}','{ID}',s)
actual=routes();matrix=[]
for n,(method,path) in enumerate(api,1):
    matches=[f for m,p,f in actual if m==method and norm(p)==norm(path)]
    matrix.append({'no':n,'method':method,'path':path,'controller':matches,
                   'source_mapped':bool(matches)})

checks={
    'exactly_30_api_specs': len(api)==30,
    'all_30_have_controller': all(r['source_mapped'] for r in matrix),
    'source_routes_no_duplicate':len({(m,norm(p)) for m,p,_ in actual})==len(actual),
    'strict_csrf_enabled': 'CookieCsrfTokenRepository.withHttpOnlyFalse()' in (java/'config/HttpSecurityBoundaryConfiguration.java').read_text(),
    'default_security_deny_all':'.anyRequest().denyAll()' in (java/'config/HttpSecurityBoundaryConfiguration.java').read_text(),
    'cart_put_remains_denied': '"/api/v1/me/cart/items/{variantId}"' not in (java/'config/HttpSecurityBoundaryConfiguration.java').read_text(),
    'private_rsa_not_embedded': not list(ROOT.rglob('*-private.pem')),
    'private_rsa_env': 'CYBERPHONE_V36_ACCESS_PRIVATEKEY_ABSOLUTE_PATH' in (ROOT/'scripts/start-backend.ps1').read_text(),
    'no_old_http_paths':not list((java/'account').rglob('*Controller.java')) or all('cyberphone.com' in p.read_text() for p in (java/'account').rglob('*Controller.java')),
    'fresh_dev_seven_sequences': all('CREATE SEQUENCE [dbo].[Seq_'+x+'_Id]' in (ROOT/'database/sqlserver/00_SETUP_ALL_DEV.sql').read_text() for x in ('AppUser','Customer','AuthSession','Category','Product','ProductVariant','ProductImage')),
    'fresh_test_seven_sequences': all('CREATE SEQUENCE [dbo].[Seq_'+x+'_Id]' in (ROOT/'database/sqlserver/00_SETUP_ALL_TEST.sql').read_text() for x in ('AppUser','Customer','AuthSession','Category','Product','ProductVariant','ProductImage')),
    'migration_non_destructive': 'DROP DATABASE' not in (ROOT/'database/sqlserver/04_CODE0072_SPRINT2_SEQUENCE_MIGRATION_DEV.sql').read_text(),
    'admin_bootstrap_disabled_default': 'CYBERPHONE_DEV_BOOTSTRAP_ADMIN:false' in (ROOT/'backend/src/main/resources/application.properties').read_text(),
    'role_version_bumped': 'u.setRoleVersion(u.getRoleVersion()+1)' in (java/'account/service/S2AdminUserService.java').read_text(),
    'no_register_default_admin': 'roles.findByCode("CUSTOMER")' in (java/'account/service/S2AuthService.java').read_text(),
    'auth_bcrypt': 'BCryptPasswordEncoder(12)' in (java/'account/service/S2AuthService.java').read_text(),
    'refresh_hash': 's.setRefreshTokenHash(sha(tokens.refreshToken()))' in (java/'account/service/S2AuthService.java').read_text(),
    'authorization_gate': 'gate.evaluate' in (java/'account/service/S2RequestAccess.java').read_text(),
    'origin_sql_guard_unchanged': 'encrypt=true' in (ROOT/'backend/setup-local.ps1').read_text(),
    'no_secret_local_file_shipped': not (ROOT/'config/backend.local.env').exists(),
    'masterprompt_reference_exists': (ROOT/'reference/AI_Universal_Software_Project_MasterPrompt_v2_0.zip').is_file(),
    'v15_reference_exists': (ROOT/'reference/CyberPhone_Reworked_S1-S6_V15_JPA_CANDIDATE.zip').is_file(),
}
output={'checks':checks,'total':len(checks),'passed':sum(checks.values()),'routes':matrix,
        'classification':'STATIC_SOURCE_ONLY_NOT_MAVEN_OR_SQL_INTEGRATION'}
if '--json' in sys.argv: print(json.dumps(output,ensure_ascii=False,indent=2))
else:
    for key,value in checks.items():print(('PASS ' if value else 'FAIL ')+key)
    print('SOURCE_CHECKS',sum(checks.values()),'/',len(checks))
    print('ROUTES',sum(m['source_mapped'] for m in matrix),'/30')
sys.exit(0 if all(checks.values()) else 1)
