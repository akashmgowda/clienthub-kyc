"""Exercise the complete local stack through its public gateway; no third-party Python packages."""
import json
import http.client
import os
import time
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import Request, urlopen

ENV = Path(__file__).resolve().parents[1] / ".env"
values = {}
if ENV.exists():
    for line in ENV.read_text(encoding="utf-8-sig").splitlines():
        if "=" in line and not line.lstrip().startswith("#"):
            key, value = line.split("=", 1)
            values[key] = value
values.update(os.environ)
BASE = os.environ.get("CLIENTHUB_BASE_URL", "http://localhost:8080/api")

def call(method, path, token=None, data=None, expected=200):
    headers = {"Accept": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    if data is not None:
        headers["Content-Type"] = "application/json"
    request = Request(BASE + path, json.dumps(data).encode() if data is not None else None, headers, method=method)
    try:
        with urlopen(request, timeout=15) as response:
            status, body = response.status, response.read()
    except HTTPError as error:
        status, body = error.code, error.read()
    if status != expected:
        raise AssertionError(f"{method} {path}: expected {expected}, got {status}")
    return json.loads(body) if body and status < 300 else None

def login(email, password):
    return call("POST", "/auth/login", data={"email": email, "password": password})["accessToken"]

def main():
    # Wait for both authentication and KYC migrations, not simply gateway process health.
    deadline = time.monotonic() + 180
    while True:
        try:
            call("GET", "/health")
            analyst = login("analyst@example.com", values["DEMO_PASSWORD"])
            admin = login("reviewer@example.com", values["REVIEWER_PASSWORD"])
            call("GET", "/kyc", analyst)
            call("GET", "/audit", admin)
            break
        except (OSError, http.client.HTTPException, AssertionError, json.JSONDecodeError):
            if time.monotonic() >= deadline:
                raise
            time.sleep(3)
    print("PASS: services ready and both roles authenticated")
    call("GET", "/auth/me", analyst)
    call("POST", "/auth/login", data={"email":"analyst@example.com", "password":"wrong-password"}, expected=401)
    call("GET", "/kyc", expected=401)
    call("GET", "/kyc/reviews", analyst, expected=403)
    call("GET", "/audit", analyst, expected=403)
    print("PASS: authentication and role boundaries")
    draft = call("POST", "/kyc", analyst, {"firstName":"Smoke","email":None}, 201)
    record_id = draft["id"]
    call("GET", "/kyc/" + record_id, admin, expected=404)
    call("POST", "/kyc/" + record_id + "/submit", analyst, expected=400)
    full = {"firstName":"Smoke","lastName":"Test","email":"fictional@example.com","phone":"+91 9999999999",
            "dateOfBirth":"1990-01-01","address1":"Sample street","city":"Bengaluru","state":"Karnataka",
            "postalCode":"000000","country":"India","documentType":"Passport","documentNumber":"DEMO123","declaration":True,
            "version":draft["version"]}
    updated = call("PUT", "/kyc/" + record_id, analyst, full)
    assert updated["id"] == record_id
    call("PUT", "/kyc/" + record_id, analyst, full, expected=409)
    submitted = call("POST", "/kyc/" + record_id + "/submit", analyst)
    assert submitted["status"] == "PENDING_REVIEW"
    call("PUT", "/kyc/" + record_id, analyst, full, expected=409)
    call("POST", "/kyc/" + record_id + "/review", analyst, {"status":"APPROVED"}, expected=403)
    print("PASS: draft CRUD, stale version, validation, submit, permissions")
    assert any(row["id"] == record_id for row in call("GET", "/kyc/reviews", admin))
    call("POST", "/kyc/" + record_id + "/review", admin, {"status":"NEEDS_CHANGES","note":" "}, expected=400)
    changes = call("POST", "/kyc/" + record_id + "/review", admin, {"status":"NEEDS_CHANGES","note":"Check sample city"})
    assert changes["status"] == "NEEDS_CHANGES"
    full["version"] = changes["version"]
    full["city"] = "Mysuru"
    call("PUT", "/kyc/" + record_id, analyst, full)
    call("POST", "/kyc/" + record_id + "/submit", analyst)
    approved = call("POST", "/kyc/" + record_id + "/review", admin, {"status":"APPROVED","note":"Sample verified"})
    assert approved["status"] == "APPROVED"
    assert call("GET", "/kyc/" + record_id, analyst)["city"] == "Mysuru"
    call("DELETE", "/kyc/" + record_id, analyst, expected=409)
    disposable = call("POST", "/kyc", analyst, {"firstName":"Disposable"}, 201)
    call("DELETE", "/kyc/" + disposable["id"], analyst, expected=204)
    call("GET", "/kyc/" + disposable["id"], analyst, expected=404)
    print("PASS: review, rework, resubmission, approval and draft deletion")
    deadline = time.monotonic() + 90
    required = {"CREATED","UPDATED","SUBMITTED","NEEDS_CHANGES","APPROVED"}
    while True:
        events = call("GET", "/audit", admin)
        observed = {e["action"] for e in events if e["applicationId"] == record_id}
        if required <= observed and any(e["applicationId"] == disposable["id"] and e["action"] == "DELETED" for e in events):
            break
        if time.monotonic() >= deadline:
            raise AssertionError("Audit events did not arrive")
        time.sleep(3)
    print("PASS: audit events delivered across service boundary")
    print("End-to-end smoke test passed. One fictional approved application retained.")

if __name__ == "__main__":
    main()
