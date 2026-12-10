#!/usr/bin/env python3
"""Verify namespace migration, paths, Maven coordinates and safe source layout."""
from pathlib import Path
import re,sys,xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1]
java=root/'backend/src/main/java/cyberphone/com'
test=root/'backend/src/test/java/cyberphone/com'
assert java.exists() and test.exists(), 'New Java namespace paths missing'
assert not (root/'backend/src/main/java/vn').exists(), 'Old Java namespace still exists'
assert not (root/'backend/src/test/java/vn').exists(), 'Old test namespace still exists'
assert (java/'CyberPhoneDatnApplication.java').exists()
fail=[];java_files=[]
for base in [java,test]:
 for file in base.rglob('*.java'):
  java_files.append(file)
  relative=file.relative_to(root/'backend/src'/('main' if base==java else 'test')/'java')
  expected='.'.join(relative.parts[:-1])
  source=file.read_text(encoding='utf-8')
  m=re.search(r'^package\s+([\w.]+)\s*;',source,re.M)
  if not m or m.group(1)!=expected:fail.append('Wrong declared package '+str(file))
  if 'vn.cyberphone.v36' in source:fail.append('Old Java package import '+str(file))
  if 'org.springframework.web.bind.annotation.restController' in source:fail.append('Broken Spring annotation '+str(file))
  if 'RestController' in file.parts or '.RestController.' in source:fail.append('Unmigrated restController '+str(file))
for old in root.glob('backend/src/**/restController'):
 if old.name == 'RestController':
  fail.append('Unmigrated RestController directory '+str(old))
for file in (root/'backend/tools').rglob('*'):
 if file.is_file():
  s=file.read_text()
  if 'vn.cyberphone.v36' in s or 'vn/cyberphone/v36' in s:fail.append('Old package in tool '+str(file))
ns={'m':'http://maven.apache.org/POM/4.0.0'}
pom=ET.parse(root/'backend/pom.xml').getroot()
if pom.findtext('m:groupId',namespaces=ns)!='cyberphone.com':fail.append('Wrong Maven groupId')
if pom.findtext('m:artifactId',namespaces=ns)!='CyberPhone_DATN':fail.append('Wrong Maven artifactId')
if pom.findtext('m:name',namespaces=ns)!='CyberPhone_DATN CODE0083':fail.append('Wrong Maven display name')
if not list(java.rglob('*.java')):fail.append('No Java application sources')
if not list(test.rglob('*.java')):fail.append('No Java test sources')
print('NAMESPACE_CHECK:', 'PASS' if not fail else 'FAIL', 'Java sources',len(java_files),'issues',len(fail))
for item in fail:print('FAIL:',item)
if fail:sys.exit(1)
