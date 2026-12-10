#!/usr/bin/env python3
"""Read-only/local HTTP smoke; run only after manual DB/JPA and backend startup.
Does not send credentials or mutate data. Never asserts full business readiness.
"""
import argparse
import json
import sys
import urllib.error
import urllib.parse
import urllib.request

def request(base, method, path):
    req = urllib.request.Request(base+path, method=method, headers={'Accept':'application/json'})
    try:
        with urllib.request.urlopen(req, timeout=6) as response:
            return response.status, response.read(256*1024)
    except urllib.error.HTTPError as response:
        return response.code, response.read(256*1024)

def main():
    p=argparse.ArgumentParser()
    p.add_argument('--base',default='http://127.0.0.1:8080')
    args=p.parse_args()
    u=urllib.parse.urlsplit(args.base)
    if u.scheme!='http' or u.hostname not in ('127.0.0.1','localhost') or not u.port or u.path not in ('','/') or u.username or u.password or u.query or u.fragment:
        p.error('Only local http://127.0.0.1:<port> without path/query allowed')
    base=f'http://{u.hostname}:{u.port}'
    cases=[
        ('GET','/api/v1/me',401),
        ('GET','/api/v1/admin/users',401),
        ('POST','/api/v1/auth/login',403),
        ('GET','/api/v1/products?size=0',400),
    ]
    passed=0
    for method,path,expected in cases:
        status,_=request(base,method,path)
        if status!=expected:
            raise AssertionError(f'{method} {path}: HTTP {status}, expected {expected}')
        passed+=1
    for path in ('/api/v1/products','/api/v1/categories'):
        status,body=request(base,'GET',path)
        if status!=200: raise AssertionError(f'GET {path}: HTTP {status}, expected 200 with DB integration')
        doc=json.loads(body)
        if not isinstance(doc,dict) or 'data' not in doc or 'meta' not in doc:
            raise AssertionError(f'{path}: missing data/meta wrapper')
        passed+=1
    print(f'PASS: {passed} local HTTP smoke checks (NOT comprehensive E2E)')

if __name__=='__main__':
    try: main()
    except (AssertionError,ConnectionError,TimeoutError,urllib.error.URLError,ValueError,json.JSONDecodeError) as exc:
        # Error output contains method and route only; avoid dumping requests/responses or secrets.
        print('HTTP smoke FAIL/BLOCKED: '+type(exc).__name__,file=sys.stderr)
        sys.exit(1)
