"""Tiny dependency-free consistency check for the current CyberPhone V15 structure.
Not an integration test; use Maven/Vite/SQL Server for runtime assurance.
"""
from pathlib import Path
import json
import re

ROOT=Path(__file__).resolve().parents[1]
CODE=ROOT/'backend/src/main/java/vn/cyberphone'
interfaces=sorted(CODE.rglob('*Service.java'))
for interface in interfaces:
    if interface.name.endswith('ServiceImpl.java') or interface.stem in ('AccountUserDetailsService','JwtService'): 
        continue
    candidates=list(CODE.rglob(f'{interface.stem}Impl.java'))
    assert len(candidates)==1,f'Expected one implementation for {interface.relative_to(CODE)}, found {len(candidates)}'
    code=candidates[0].read_text(encoding='utf-8')
    assert re.search(r'\bimplements\s+'+re.escape(interface.stem)+r'\b',code),candidates[0].name

frontend=ROOT/'frontend'
assert json.loads((frontend/'package.json').read_text(encoding='utf-8'))['version']=='15.0.0'
assert (ROOT/'database/00_SETUP_ALL_DEV.sql').is_file()
assert (ROOT/'database/VERIFY_SCHEMA_READ_ONLY.sql').is_file()
assert len(list((ROOT/'backend/src/test').rglob('*Test.java')))==7
assert (CODE/'common/util/SharedUtcTime.java').is_file()
expected={'account','catalog','discount','favorite','order','payment','warehouse','chat','report','common','config','security','exception'}
actual={p.name for p in CODE.iterdir() if p.is_dir()}
assert expected<=actual,f'Missing V15 feature/shared packages: {expected-actual}'
print(f'PASS: {len(interfaces)} service contracts and implementations, SQL entry points, V15 metadata, 7 Java tests, feature packages')
