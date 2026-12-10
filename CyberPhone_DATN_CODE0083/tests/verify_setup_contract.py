#!/usr/bin/env python3
"""Offline contract checks for V15-style local setup; PowerShell runtime is NOT executed."""
from pathlib import Path
import re,sys
root=Path(__file__).resolve().parents[1]
read=lambda path: path.read_text(encoding='utf-8-sig')
w=read(root/'backend/setup-local.ps1')
r=read(root/'backend/run-backend.ps1')
loader=read(root/'scripts/start-backend.ps1')
example=read(root/'config/backend.local.env.example')
ignore=read(root/'.gitignore')
sql=read(root/'database/sqlserver/00_CODE0083_SETUP_DEV.sql')
checks = {
 'Secure interactive prompt': "Read-Host 'SQL Server password (hidden)' -AsSecureString" in w,
 'No password echo': not re.search(r'Write-(?:Output|Host)\s+.*\$Password\b', w),
 'One-time no-override condition': '$complete -and -not $Reconfigure' in w,
 'Manual override requires confirmation': "Is-Yes 'Existing config was found" in w,
 'Keys generated from JDK source': "GenerateDevRsaKeys.java" in w and "& $Java.Source $Generator $KeyDir" in w,
 'SQL hostname/port validated': 'TryParse($PortString' in w and 'Invalid SQL host' in w,
 'Two distinct RSA key paths': all(x in w for x in ['CYBERPHONE_V36_ACCESS_PUBKEY_ABSOLUTE_PATH','CYBERPHONE_V36_REFRESH_PUBKEY_ABSOLUTE_PATH']),
 'Local DEV TLS encryption plus loopback restriction': all(x in w for x in ['encrypt=true;trustServerCertificate=$TrustCert', '$IsLoopback', "'localhost','127.0.0.1'"]),
 'No JDBC password inline': 'password=' not in w.lower().replace('cyberphone_v36_db_password=', ''),
 'Run wrapper selects a mode and the loader reads separate DEV/TEST config files': 'scripts\\start-backend.ps1' in r and 'DbMode' in r and all(name in loader for name in ['backend.local.env','backend.test.local.env']),
 'Loader rejects unexpected keys': "if ($allowed -notcontains $name)" in loader,
 'Git ignore DEV/TEST user config, backup and local keys': all(x in ignore for x in ['config/backend.local.env','config/backend.test.local.env','config/backend.local.env.backup-*','.local/']),
 'DEV database reset disabled by default': bool(re.search(r'DECLARE\s+@RESET_EXISTING_DEV_DATABASE\s+bit\s*=\s*0',sql)),
 'Database name is isolated to CODE0083': all(x in sql for x in ['CREATE DATABASE [Cyberphone_DATN_CODE0083]','DROP DATABASE [Cyberphone_DATN_CODE0083]','USE [Cyberphone_DATN_CODE0083]']),
 'Setup aliases remain identical': (root/'database/sqlserver/00_SETUP_ALL_DEV.sql').read_bytes() == (root/'database/sqlserver/00_CODE0083_SETUP_DEV.sql').read_bytes(),
 'Local setup points to isolated database': 'databaseName=Cyberphone_DATN_CODE0083' in w and "'Cyberphone_DATN_CODE0083'" in w,
 'Example password blank': bool(re.search(r'^CYBERPHONE_V36_DB_PASSWORD=\s*$',example,re.M))
}
for name, ok in checks.items(): print(('PASS' if ok else 'FAIL')+' | '+name)
print('Setup contract offline:',sum(checks.values()),'/',len(checks))
if not all(checks.values()): sys.exit(1)
