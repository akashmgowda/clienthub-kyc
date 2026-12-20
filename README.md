# ClientHub KYC

A fictional full-stack client onboarding application for learning React, Java and PostgreSQL. **Never use real identity data.** The AWS deployment milestone is intentionally deferred.

## Quick start (Windows)

Prerequisites: Git, Docker Desktop with Linux containers and Docker Compose. Existing Node.js (24 LTS), JDK 21 and Maven are useful for development but not required for the containerized application.

Stop the old Spring Boot process on port 8080 and Vite on port 5173 if running. In PowerShell, from the repository root:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\New-LocalEnv.ps1
docker compose up --build -d
docker compose ps
```

The first command generates random passwords and keys in an ignored local `.env` file. Run it only once; it will not overwrite an existing file. The first build downloads dependencies and images. Wait for the services to finish starting. Open http://localhost:5173 and sign in as:

| Account | Role | Password |
|---|---|---|
| analyst@example.com | ANALYST | `DEMO_PASSWORD` in .env |
| reviewer@example.com | ADMIN | `REVIEWER_PASSWORD` in .env |

Sign out to switch accounts. Create a draft, complete the four-step form, submit, sign in as reviewer, open Review queue, request changes with a note or approve. The analyst can edit and resubmit applications needing changes. Approved applications remain read-only. Administrators cannot review their own applications. The Audit trail is admin-only.

To stop without losing your records:

```powershell
docker compose down
```

Restart with `docker compose up -d`. **Do not run `docker compose down -v`** unless you expressly want to erase the three new databases. The old database at port 5433 is not touched. Old records are not copied automatically; start with new fictional records or follow the optional migration guidance below.

### Run only services, develop React normally

Stop containerized web and start Vite:

```powershell
docker compose stop web
npm ci
npm run dev
```

Vite proxies `/api` to the gateway at localhost:8080. The frontend talks to one public API even though each backend is independent. Use `npm run dev` for hot reload, or `docker compose up --build -d web` for the container.

## Architecture

```mermaid
flowchart LR
    UI[React + TypeScript / Redux / TanStack Query] --> GW[Spring Cloud Gateway :8080]
    GW --> A[Auth service :8081]
    GW --> K[KYC service :8082]
    GW --> AU[Audit service :8083]
    A --> AD[(Auth PostgreSQL)]
    K --> KD[(KYC PostgreSQL)]
    K --> O[Transactional outbox worker]
    O -->|HTTP with internal key / retry| AU
    AU --> AUD[(Audit PostgreSQL)]
```

Each Java service is a standalone Spring Boot application, built from its own Maven module under `services/`. Gateway uses Spring Cloud Gateway Server MVC. Auth issues short-lived HS256 JWTs after BCrypt password verification. The gateway **and** backend services verify signed JWTs and roles; KYC checks ownership and workflow state in its service layer. The internal audit endpoint is not routed through the gateway and requires a separate random key.

KYC records and outbox rows commit in the same PostgreSQL transaction. A scheduled worker sends metadata (not document fields) to Audit, which inserts events idempotently by UUID. Audit downtime does not block KYC writes; delivery retries after a backoff, and events may appear a few seconds later. PostgreSQL databases are independent; there are no service-to-service joins or shared tables.

This is local learning architecture, not a production security baseline: secrets are supplied via environment, JWT uses a shared HMAC signing key across services, transport is local HTTP, the demo seed profile is local, and the audit worker is polling rather than a broker. External TLS, asymmetric JWT keys/rotation, centralized logging, rate limiting, durable broker and monitoring can be considered before real deployment. Do not expose local Compose ports to the internet.

## Database / pgAdmin

Register servers in pgAdmin with hostname localhost and the following database settings. Passwords are the corresponding keys in your .env.

| Service | Host port | Database | User | Password key |
|---|---:|---|---|---|
| Auth | 5541 | auth_db | auth_user | AUTH_DB_PASSWORD |
| KYC | 5542 | kyc_db | kyc_user | KYC_DB_PASSWORD |
| Audit | 5543 | audit_db | audit_user | AUDIT_DB_PASSWORD |

Flyway automatically creates and evolves schemas on service startup. Inspect tables using:
```sql
-- In auth_db (do not select password_hash for screenshots)
SELECT email, role, enabled FROM app_users;
-- In kyc_db
SELECT id, status, owner_email, version, updated_at FROM kyc_applications ORDER BY updated_at DESC;
SELECT id, action, attempts, next_attempt_at FROM audit_outbox;
-- In audit_db
SELECT application_id, actor, action, occurred_at FROM audit_events ORDER BY occurred_at DESC;
```

Legacy `backend/` is intentionally preserved for learning and fallback. The old local PostgreSQL (port 5433) remains unchanged. If you want old fictional records, back up the old database with pgAdmin first, stop KYC writes, and use pgAdmin export/import for the common columns of `kyc_applications` into the new KYC database (exclude the new review_note column). Preserve UUID, owner_email, timestamps and version. Ensure owner accounts exist in the new Auth database. Verify counts before resuming. Do not copy real data or overwrite the new tables. New audit history begins at the time of migration, not retroactively.

## API and Postman

Gateway base URL: `http://localhost:8080/api`. Existing authentication/CRUD paths remain compatible.

| Method | Path | Access | Expected success |
|---|---|---|---|
| GET | /health | public | 200 |
| POST | /auth/login | public | 200, accessToken |
| GET | /auth/me | analyst/admin | 200 |
| GET | /kyc | owner records | 200 |
| POST | /kyc | analyst/admin | 201 |
| GET | /kyc/{id} | owner | 200 |
| PUT | /kyc/{id} | owner (draft/needs changes) | 200 |
| POST | /kyc/{id}/submit | owner | 200 |
| DELETE | /kyc/{id} | owner (draft only) | 204 |
| GET | /kyc/reviews | admin | 200 |
| POST | /kyc/{id}/review | admin, not owner | 200 |
| GET | /audit | admin | 200, latest 100 events |

Use the same Postman collection and bearer-token setup. For review send JSON e.g. `{"status":"NEEDS_CHANGES","note":"Check sample address"}` or `{"status":"APPROVED","note":"Verified"}` with reviewer bearer token. Save the `version` returned in an application response and send it with updates for stale-edit detection. Unauthorized requests return 401, role violations 403, non-owned records 404, invalid data 400 and conflicting state/version 409.

## Automated checks

```powershell
npm ci
npm run lint
npm test
npm run build
mvn -f services/pom.xml verify
# Requires running Compose and Python 3; uses generated demo credentials in .env.
python scripts/smoke.py
```

Smoke creates fictional records and validates authentication, owner/role enforcement, draft CRUD, invalid submissions, optimistic version checks, review, rework, final approval and asynchronous audit delivery. It intentionally retains one approved test record. GitHub Actions defines frontend, Maven and full Compose smoke jobs.

## Learning map

- Frontend: `src/pages`, `src/validation`, `src/hooks`, `src/components/common`, `src/api`, `src/store`. React Hook Form + Zod, Redux session, Axios interceptors, TanStack Query caching, Tailwind 4 components, route lazy loading, debounced search, useMemo, error boundary, Vitest + React Testing Library.
- Backend: `services/auth-service` (JWT, password hashing, JDBC); `services/kyc-service` (controller/service/repository, Hibernate/JPA, validation, transactions, @Version, outbox); `services/audit-service` (JDBC, idempotency); `services/api-gateway` (routing, authentication).
- SQL: `services/*/src/main/resources/db/migration` (DDL, indexes, constraints, independent database schemas), pgAdmin queries above.
- Docker: `compose.yaml`, `services/Dockerfile`, `Dockerfile`, `docker/nginx.conf`.
- Milestone 10: AWS deployment planned separately after local learning and verification.
