#!/usr/bin/env python3
"""Static contract for isolated DEV/TEST local launch modes; never reads local env files."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
wrapper = (ROOT / "backend/run-backend.ps1").read_text(encoding="utf-8")
launcher = (ROOT / "scripts/start-backend.ps1").read_text(encoding="utf-8")
vite = (ROOT / "frontend/vite.config.js").read_text(encoding="utf-8")
package = (ROOT / "frontend/package.json").read_text(encoding="utf-8")
client = (ROOT / "frontend/src/services/api.js").read_text(encoding="utf-8")
example = (ROOT / "config/backend.test.local.env.example").read_text(encoding="utf-8")
profile = (ROOT / "backend/src/main/resources/application-local-test.properties").read_text(encoding="utf-8")
ignore = (ROOT / ".gitignore").read_text(encoding="utf-8")

checks = {
    "backend mode defaults to DEV and supports explicit TEST":
        "[ValidateSet('Dev','Test')][string]$DbMode = 'Dev'" in wrapper,
    "TEST selects a separate env file/database/port/profile": all(x in launcher for x in (
        "backend.test.local.env", "Cyberphone_DATN_CODE0083_TEST", "'8081'", "'local-test'")),
    "DEV selects its own env file/database/port/profile": all(x in launcher for x in (
        "backend.local.env", "Cyberphone_DATN_CODE0083'", "'8080'", "'local'")),
    "old DB/Spring process overrides are cleared": all(x in launcher for x in (
        "SPRING_DATASOURCE_URL", "SPRING_APPLICATION_JSON", "SetEnvironmentVariable($name, $null, 'Process')")),
    "database guard runs before the validation runner":
        launcher.index("Database configuration mismatch") < launcher.index("$Runner = Join-Path"),
    "TEST example has matching isolated DB and reset URL": all(x in example for x in (
        "databaseName=Cyberphone_DATN_CODE0083_TEST", "CYBERPHONE_V36_DB_NAME_EXPECTED=Cyberphone_DATN_CODE0083_TEST",
        "http://127.0.0.1:5174/reset-password")),
    "real TEST env is ignored by Git": "config/backend.test.local.env" in ignore,
    "TEST profile keeps mutation flags disabled by default": all(x in profile for x in (
        "CHECKOUT_WRITES_ENABLED:false", "FULFILLMENT_WRITES_ENABLED:false",
        "PAYMENT_RECONCILE_ENABLED:false", "COMMUNITY_WRITES_ENABLED:false")),
    "Vite modes have distinct hosts, ports and proxy targets": all(x in vite for x in (
        "mode === 'local-test'", "127.0.0.1", "5174", "5173", "8081", "8080", "strictPort: true")),
    "npm scripts select local DEV and TEST modes": all(x in package for x in (
        "vite --mode local-dev --host localhost", "vite --mode local-test --host 127.0.0.1")),
    "both local modes ignore VITE_API_ORIGIN and use proxy-relative APIs": all(x in client for x in (
        "['local-dev', 'local-test']", "localViteMode ? ''")),
}
failed = [name for name, passed in checks.items() if not passed]
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} | {name}")
print(f"Local run-mode contract: {len(checks)-len(failed)}/{len(checks)}")
if failed:
    raise SystemExit(1)
