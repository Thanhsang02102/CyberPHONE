"""Read-only HTTP smoke for a running TEST server and two real CUSTOMER sessions."""
import json
import os
import urllib.error
import urllib.request
from urllib.parse import urlsplit

base = os.environ.get("CP_TEST_API", "http://localhost:8080/api/v1").rstrip("/")
url = urlsplit(base)
if url.scheme not in ("http", "https") or url.hostname not in ("localhost", "127.0.0.1", "::1") or url.path != "/api/v1":
    raise SystemExit("Use the local TEST API at /api/v1")
token_a = os.environ.get("CP_TEST_CUSTOMER_A")
token_b = os.environ.get("CP_TEST_CUSTOMER_B")
if not token_a or not token_b or token_a == token_b:
    raise SystemExit("Set CP_TEST_CUSTOMER_A and CP_TEST_CUSTOMER_B to distinct TEST sessions")


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args):
        return None


client = urllib.request.build_opener(NoRedirect())


def get(path, token, expected):
    headers = {"Authorization": "Bearer " + token} if token else {}
    try:
        with client.open(urllib.request.Request(base + path, headers=headers), timeout=10) as response:
            status, data = response.status, response.read()
    except urllib.error.HTTPError as e:
        status, data = e.code, None
    if status != expected:
        raise SystemExit(f"Expected HTTP {expected}, received {status} for {path}")
    print(f"PASS HTTP {expected} {path}")
    return json.loads(data)["data"] if data else None


get("/me/orders", None, 401)
page = get("/me/orders?page=0&size=1", token_a, 200)
if not page["content"]:
    raise SystemExit("Seed an ONLINE order for A in TEST")
order_id = page["content"][0]["id"]
if not isinstance(order_id, str) or not order_id.isascii() or not order_id.isdecimal():
    raise SystemExit("Expected a decimal string ID")
path = "/me/orders/" + order_id
detail = get(path, token_a, 200)
if detail["order"]["id"] != order_id or not detail["items"]:
    raise SystemExit("Detail does not match the listed order")
get("/me/orders?page=0&size=1", token_b, 200)
get(path, token_b, 404)
get("/me/orders?page=-1", token_a, 400)
