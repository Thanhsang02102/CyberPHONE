#!/usr/bin/env python3
"""Static safety audit of CODE0083 database setup; NOT a SQL Server runtime test."""
from pathlib import Path
import re

root = Path(__file__).resolve().parents[1]


def read(path):
    return path.read_text(encoding="utf-8-sig")


dev = read(root / "database/sqlserver/00_CODE0083_SETUP_DEV.sql")
test = read(root / "database/sqlserver/00_SETUP_ALL_TEST.sql")
preflight = read(root / "backend/src/main/java/cyberphone/com/ops/BackendEnvironmentPreflight.java")
bootstrap = read(root / "backend/src/main/java/cyberphone/com/config/DevAdminBootstrapConfiguration.java")
local_path = root / "config/backend.local.env"
local = read(local_path) if local_path.exists() else ""
example = read(root / "config/backend.local.env.example")
setup = read(root / "backend/setup-local.ps1")
launcher = read(root / "scripts/start-backend.ps1")
keys = read(root / "backend/tools/GenerateDevRsaKeys.java")
test_migrations = [
    "05_CODE0074_DISCOUNT_SEQUENCE_MIGRATION_TEST.sql",
    "06_CODE0075_WAREHOUSE_DRAFT_SEQUENCES_TEST.sql",
    "07_CODE0078_STOCK_POS_SEQUENCES_TEST.sql",
]
checks = {
    "DEV DB name and USE": "CREATE DATABASE [Cyberphone_DATN_CODE0083]" in dev and "USE [Cyberphone_DATN_CODE0083]" in dev,
    "DEV reset targets only CODE0083": "DROP DATABASE [Cyberphone_DATN_CODE0083];" in dev,
    "DEV reset default off": bool(re.search(r"DECLARE\s+@RESET_EXISTING_DEV_DATABASE\s+bit\s*=\s*0\s*;", dev, re.I)),
    "DEV reset requires explicit opt-in": "IF @RESET_EXISTING_DEV_DATABASE <> 1" in dev and dev.index("IF @RESET_EXISTING_DEV_DATABASE <> 1") < dev.index("DROP DATABASE [Cyberphone_DATN_CODE0083];"),
    "DEV guard across GO batches": "sp_set_session_context" in dev and "SESSION_CONTEXT(N'CyberPhoneDatnDevSetupAuthorized')" in dev,
    "DEV fails closed when reset refused": "THROW 51011" in dev and "THROW 51010" in dev,
    "TEST is isolated and non-destructive": "Cyberphone_DATN_CODE0083_TEST" in test and "DROP DATABASE" not in test,
    "Readonly guards match isolated DB names": all(
        all(name in read(root / "database/sqlserver" / filename) for name in ["Cyberphone_DATN_CODE0083", "Cyberphone_DATN_CODE0083_TEST"])
        for filename in ["02_VERIFY_SCHEMA_READONLY.sql", "03_VERIFY_COLUMNS_FKS_READONLY.sql"]
    ),
    "TEST migrations target isolated TEST DB": all("Cyberphone_DATN_CODE0083_TEST" in read(root / "database/sqlserver" / filename) for filename in test_migrations),
    "Preflight allows only CODE0083 DB names": all(name in preflight for name in ['expected.equalsIgnoreCase("Cyberphone_DATN_CODE0083")', 'expected.equalsIgnoreCase("Cyberphone_DATN_CODE0083_TEST")']) and 'expected.equalsIgnoreCase("Cyberphone_DATN")' not in preflight,
    "Admin bootstrap is restricted to local CODE0083 DEV": "databaseName=Cyberphone_DATN_CODE0083(?:;.*)?$" in bootstrap and "databaseName=Cyberphone_DATN(?:_CODE0083)?" not in bootstrap,
    "Config starter targets isolated DEV DB": "databaseName=Cyberphone_DATN_CODE0083;" in example and "CYBERPHONE_V36_DB_NAME_EXPECTED=Cyberphone_DATN_CODE0083" in example,
    "Example contains no passwords or keys": bool(re.search(r"^CYBERPHONE_V36_DB_PASSWORD=\s*$", example, re.M)) and bool(re.search(r"^CYBERPHONE_V36_ACCESS_PUBKEY_ABSOLUTE_PATH=\s*$", example, re.M)),
    "Optional local config targets isolated DEV DB": not local or ("databaseName=Cyberphone_DATN_CODE0083;" in local and "CYBERPHONE_V36_DB_NAME_EXPECTED=Cyberphone_DATN_CODE0083" in local),
    "Interactive setup targets isolated DB": all(value in setup for value in ["Read-Host", "-AsSecureString", "backend.local.env", "CYBERPHONE_V36_DB_PASSWORD", "Cyberphone_DATN_CODE0083", "Reconfigure"]),
    "Generator uses RSA 3072 and refuses overwrite": "generator.initialize(3072)" in keys and "StandardOpenOption.CREATE_NEW" in keys,
    "Env loader preserves required property names": "CYBERPHONE_V36_DB_PASSWORD" in read(root / "scripts/start-backend.ps1"),
    "Local launcher scopes DB/profile/port by selected mode": all(value in launcher for value in ["ValidateSet('Dev','Test')", "backend.test.local.env", "$env:SPRING_PROFILES_ACTIVE = $ExpectedProfile", "$env:SERVER_PORT = $ExpectedPort", "CYBERPHONE_V36_DB_NAME_EXPECTED"]),
    "TEST profile defaults write flags off and TEST reset URL is isolated": all(value in read(root / "backend/src/main/resources/application-local-test.properties") for value in ["CHECKOUT_WRITES_ENABLED:false", "PAYMENT_RECONCILE_ENABLED:false", "127.0.0.1:5174/reset-password"]),
    "Convenience run wrapper exists": (root / "backend/run-backend.ps1").exists() and (root / "backend/setup-local.ps1").exists(),
}
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + " | " + name)
assert all(checks.values()), "Static CODE0083 DB setup audit failed"
print("TOTAL", sum(checks.values()), "/", len(checks), "PASS | Static only")
