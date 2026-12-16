"""Kiểm tra tĩnh đơn giản cho chú thích và cấu trúc V15 (không cần dependency ngoài)."""
from pathlib import Path
import re,sys
root=Path(__file__).resolve().parents[1]
base=root/'backend/src/main/java/vn/cyberphone'
errors=[]
source_files=sorted(base.rglob('*.java'))
for folder in ['service','repository','security','exception','restController']:
    files=[p for p in source_files if folder in p.relative_to(base).parts]
    for p in files:
        src=p.read_text(encoding='utf-8')
        if not re.search(r'\* Task: S\d+-\d+ \| \S+',src):
            errors.append(f'{p.relative_to(root)}: thiếu Task/Owner')
        if not (re.search(r'(?m)^\s*// \[S\d+-\d+\]',src) or folder in ('repository','security','exception')):
            errors.append(f'{p.relative_to(root)}: thiếu chú thích phương thức')
    print(f'{folder}: {len(files)} file')

for p in list((base/'account/repository').glob('*.java')) + list((base/'catalog/repository').glob('*.java')):
    src=p.read_text(encoding='utf-8')
    if 'extends JpaRepository<' not in src and 'extends org.springframework.data.jpa.repository.JpaRepository<' not in src:
        errors.append(f'{p.name}: cần rà loại Repository')

if errors:
    print('\n'.join(errors),file=sys.stderr)
    sys.exit(1)
print('PASS: Task/Owner and source comments checked in the current module folders.')
