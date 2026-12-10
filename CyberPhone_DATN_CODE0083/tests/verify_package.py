#!/usr/bin/env python3
"""Verify that the CODE0083 release manifest covers all distributable source files."""
from pathlib import Path
import hashlib
import sys
root=Path(__file__).resolve().parents[1]
manifest=root/'CHECKSUMS_SHA256.txt'
if not manifest.exists(): raise SystemExit('Missing CHECKSUMS_SHA256.txt')
entries={}
for line in manifest.read_text(encoding='utf-8').splitlines():
    if not line: continue
    digest,sep,relative=line.partition('  ')
    if not sep or len(digest)!=64 or any(x in relative for x in ('\\','\r','\n')):
        raise SystemExit('Malformed manifest row')
    candidate=root/relative
    if candidate.is_symlink() or not candidate.is_file() or hashlib.sha256(candidate.read_bytes()).hexdigest()!=digest:
        raise SystemExit(f'Package checksum mismatch: {relative}')
    if relative in entries: raise SystemExit(f'Duplicate manifest entry: {relative}')
    entries[relative]=digest

excluded_dirs={'.idea','.local','node_modules','target','dist'}
excluded_files={'CHECKSUMS_SHA256.txt'}
expected=set()
for candidate in root.rglob('*'):
    if not candidate.is_file(): continue
    relative=candidate.relative_to(root).as_posix()
    if candidate.is_symlink(): raise SystemExit(f'Symlink is not distributable: {relative}')
    if candidate.name in excluded_files or candidate.name == 'backend.local.env' or any(part in excluded_dirs for part in candidate.relative_to(root).parts):
        continue
    if candidate.name.startswith('backend.local.env.backup-'):
        continue
    expected.add(relative)
missing=expected-set(entries)
extra=set(entries)-expected
if missing: raise SystemExit('Unhashed package files: '+', '.join(sorted(missing)[:10]))
if extra: raise SystemExit('Stale manifest entries: '+', '.join(sorted(extra)[:10]))
print(f'Package source/file SHA-256 verification PASS: {len(entries)} distributable files')
