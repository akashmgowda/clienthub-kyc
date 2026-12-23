# ClientHub microservices

The Maven reactor in this directory builds four independent Spring Boot applications. The original monolithic application in ../backend is retained separately; Docker Compose at the repository root starts the microservices stack instead.

| Application | Default port | Persistence |
| --- | --- | --- |
| api-gateway | 8080 | None; routes requests and validates JWT/roles |
| auth-service | 8081 | auth_db, Spring Data JPA / Hibernate |
| kyc-service | 8082 | kyc_db, Spring Data JPA / Hibernate plus JDBC outbox |
| audit-service | 8083 | audit_db, Spring Data JPA / Hibernate |

Each business service follows controller → service → repository → database. DTOs define API payloads, entities represent persisted records, and config contains security configuration. The gateway does not need a repository or entity layer.

## Request flows

- Login: Gateway → AuthController → AuthService → UserRepository → PostgreSQL. AuthService verifies BCrypt and JwtService issues a 15-minute signed JWT.
- KYC: Gateway → KycController → KycService → KycApplicationRepository → PostgreSQL. The controller converts entities into response DTOs without changing the API fields. Ownership, optimistic locking and reviewer permissions are retained.
- Audit: KycService writes an outbox record within its existing transaction. AuditPublisher polls the outbox and sends an HTTP event to AuditController → AuditService → AuditEventRepository. The native PostgreSQL insert uses ON CONFLICT DO NOTHING for idempotent redelivery. The outbox uses JDBC for explicit SQL; JPA and JDBC share the KYC datasource and transaction. No Kafka or RabbitMQ is required for this implementation.

Flyway owns schemas; Hibernate validates them rather than creating or updating tables. Existing migrations are unchanged. The authentication demo seed also retains its idempotent PostgreSQL insert.

## Verification

From the repository root, with Java 21 and Maven installed:

```bash
mvn -B -f services/pom.xml verify
```

Use the existing local environment setup and Docker Compose instructions in the root README, then run:

```bash
docker compose up --build -d
python scripts/smoke.py
```

The existing GitHub Actions workflow runs Maven tests and the Docker Compose smoke test on pull requests.
