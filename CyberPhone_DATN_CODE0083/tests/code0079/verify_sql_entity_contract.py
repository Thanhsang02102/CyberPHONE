#!/usr/bin/env python3
"""CODE0079 static entity/SQL DDL and migration parity verification.
Does NOT connect to SQL Server or prove Hibernate JPA validate/startup.
"""
from pathlib import Path
from collections import Counter
import json,re,sys
root=Path(__file__).resolve().parents[2]
java=root/'backend/src/main/java/cyberphone/com'
sql_dir=root/'database/sqlserver'
fail=[]

def table_info(source):
    blocks=re.findall(r'CREATE TABLE\s+\[dbo\]\.\[(\w+)\]\s*\((.*?)\n\);',source,re.S|re.I)
    results={}
    for name,body in blocks:
        entries={}
        for match in re.finditer(r'^\s*\[(\w+)\]\s+((?:VARCHAR|NVARCHAR|BIGINT|INT|BIT|CHAR|DATETIME2|DECIMAL|UNIQUEIDENTIFIER)(?:\([^)]*\))?)\s+(NOT NULL|NULL)\b',body,re.M|re.I):
            col,typ,null=match.groups()
            entries[col.lower()]=(typ.upper().replace(' ',''),null.upper()=='NULL')
        results[name.lower()]=entries
    return results

def ddl_info(filename):
    script=(sql_dir/filename).read_text(encoding='utf-8-sig')
    tables=table_info(script)
    seq=set(re.findall(r'CREATE\s+SEQUENCE\s+\[dbo\]\.\[(Seq_\w+)\]',script,re.I))
    fks=set(re.findall(r'ADD\s+CONSTRAINT\s+\[FK_[\w]+\]\s+FOREIGN KEY',script,re.I))
    return tables,seq,len(fks)

dev,dev_seq,dev_fk=ddl_info('00_SETUP_ALL_DEV.sql')
test,test_seq,test_fk=ddl_info('00_SETUP_ALL_TEST.sql')
if dev!=test:fail.append('DEV/TEST CREATE TABLE schema differs')
if dev_seq!=test_seq:fail.append('DEV/TEST CREATE SEQUENCE differs')
if dev_fk!=test_fk:fail.append('DEV/TEST FK count differs')
if len(dev)!=28:fail.append(f'DEV table count {len(dev)} !=28')
if dev_fk!=60:fail.append(f'DEV FK count {dev_fk} !=60')
if sum(map(len,dev.values()))!=328:fail.append('Expected 328 SQL columns; verify parser / data dictionary')
entities={};bad_mapping=[];jpa_seq=set()
for p in java.rglob('*.java'):
    source=p.read_text(encoding='utf-8')
    names=re.findall(r'@Table\(name\s*=\s*"([^"]+)"',source)
    if not names:continue
    name=names[0].lower()
    if name in entities:fail.append('Duplicate @Table mapping '+name)
    entities[name]=str(p.relative_to(root))
    if name not in dev:
        fail.append(f'Entity table {name} is not in SQL DDL');continue
    actual={}
    for line in source.splitlines():
        if '@Column(' not in line:continue
        col=re.search(r'\bname\s*=\s*"([^"]+)"',line)
        typ=re.search(r'\bcolumnDefinition\s*=\s*"([^"]+)"',line)
        nullable=re.search(r'\bnullable\s*=\s*(true|false)',line)
        if col and typ:
            actual[col[1].lower()]=(typ[1].upper().replace(' ',''),nullable is None or nullable[1]=='true')
    expected=dev[name]
    if actual!=expected:
        for col in sorted(actual.keys()|expected.keys()):
            if actual.get(col)!=expected.get(col):bad_mapping.append((name,col,str(actual.get(col)),str(expected.get(col))))
    for seq in re.findall(r'@SequenceGenerator\([^\n]+sequenceName\s*=\s*"(?:dbo\.)?(Seq_\w+)"',source):
        jpa_seq.add(seq)
if len(entities)!=28:fail.append(f'Entity count {len(entities)} !=28')
if bad_mapping:fail.append(f'JPA @Column to SQL type/nullability differences {len(bad_mapping)}')
for seq in sorted(jpa_seq-dev_seq):fail.append('Missing JPA @SequenceGenerator sequence '+seq)
# S2IdSequence table enum maps to non-user strings, and every name must exist for fresh database.
ids=(java/'common/service/S2IdSequence.java').read_text()
explicit=set(re.findall(r'->\s*"(Seq_\w+)"',ids))
for seq in sorted(explicit-dev_seq):fail.append('Missing S2IdSequence SQL sequence '+seq)
if len(explicit)!=14:fail.append(f'Expected 14 explicit S2IdSequence maps, found {len(explicit)}')
# Additive scripts must target DEV/TEST correctly; inspect without executing them.
for scope in ('DEV','TEST'):
    name=f'07_CODE0078_STOCK_POS_SEQUENCES_{scope}.sql'
    src=(sql_dir/name).read_text(encoding='utf-8-sig')
    target='Cyberphone_DATN' + ('_TEST' if scope=='TEST' else '')
    if f"DB_NAME() <> N'{target}'" not in src:fail.append(name+' lacks target DB guard')
    for seq in ('Seq_DeviceUnit_Id','Seq_StockReceiptDevice_Id','Seq_PaymentTransaction_Id'):
        if seq not in src:fail.append(name+' missing '+seq)
    executable='\n'.join(line for line in src.splitlines() if not line.strip().startswith('--'))
    if re.search(r'\b(DROP|TRUNCATE|DELETE)\b',executable,re.I):fail.append(name+' contains destructive SQL')
report={'audit':'CODE0079_SQL_JPA_STATIC_NOT_SQL_RUNTIME',
        'status':'PASS' if not fail else 'FAIL','tables_dev':len(dev),'tables_test':len(test),
        'entity_tables':len(entities),'columns':sum(map(len,dev.values())),'foreign_keys':dev_fk,
        'fresh_sequences':len(dev_seq),'jpa_sequence_mappings':len(jpa_seq),'explicit_java_sequences':len(explicit),
        'mismatches':bad_mapping[:25],'errors':fail,
        'limitations':['SQL not executed','No Hibernate schema validation','No transaction/concurrency test']}
print(json.dumps(report,ensure_ascii=False,indent=2))
if fail:sys.exit(1)
