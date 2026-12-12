# FixForward Provider Service

Spring Boot 4 / Java 21 microservice for provider and technician lifecycle management. It owns provider profiles, technicians, skills, service areas, weekly and date-specific availability, provider verification status, and the read-only provider candidate contract consumed by Matching Service.

## Requirements

- Java 21
- Maven 3.9+
- PostgreSQL 16
- Docker (for container build/runtime)
- A valid FixForward Identity JWT for protected provider APIs

## Local setup

Create a PostgreSQL database and user, then configure:

| Variable | Purpose | Example |
|---|---|---|
| `DB_URL` | JDBC connection URL | `jdbc:postgresql://localhost:5432/provider_db` |
| `DB_USERNAME` | Database user | `fixforward` |
| `DB_PASSWORD` | Database password | supplied securely |
| `FIXFORWARD_JWT_SECRET` | Base64-encoded HS256 compatibility key | supplied securely |
| `OAUTH2_RESOURCE_SERVER_ENABLED` | Enable Identity RS256 validation for internal service tokens | `true` |
| `IDENTITY_JWKS_URI` | Identity JWKS endpoint | `http://localhost:8081/oauth2/jwks` |
| `IDENTITY_ISSUER` | Expected Identity issuer | `http://localhost:8081` |
| `OAUTH2_AUDIENCE` | Expected machine-token audience | `fixforward-internal-services` |

Never commit real secrets. Flyway runs migrations automatically; Hibernate uses schema validation rather than generating tables.

Run the service:

```bash
mvn spring-boot:run
```

The service listens on port 8080. Health is available at `GET /actuator/health`.

## API surface

| Area | Endpoint(s) | Access |
|---|---|---|
| Provider registration | `POST /api/providers` | Provider owner matching authenticated email, or admin |
| Provider self identity | `GET /api/providers/me` | `ROLE_PROVIDER`; returns only the provider profile ID |
| Provider profiles | `GET /api/providers`, `GET /api/providers/{id}`, `PUT /api/providers/{id}` | Authenticated; update requires owner/admin |
| Technicians | `/api/providers/{providerId}/technicians` | Owner/admin |
| Technician skills | `/api/providers/{providerId}/technicians/{technicianId}/skills` | Owner/admin |
| Service areas | `/api/providers/{providerId}/service-areas` | Owner/admin |
| Technician availability | `/api/providers/{providerId}/technicians/{technicianId}/availability/**` | Owner/admin |
| Provider verification | `GET /api/providers/{providerId}/verification`, `PUT` same path | Owner/admin read; admin update |
| Matching read contract | `GET /internal/v1/matching/providers` | Identity RS256 token with `matching.read` scope |

Provider ownership is resolved from the authenticated token subject and persisted provider email. Do not trust a provider ID supplied by a client as proof of ownership. Matching reads return only the documented matching data; they do not expose owner or technician contact details.

## Database migrations

Flyway scripts are under `src/main/resources/db/migration`. The current migration sequence creates the provider/technician model, skills, service areas, weekly availability and exceptions, and supported product-category relationships. Do not edit an already-applied migration; add a new versioned migration.

## Tests and verification

Run unit, Spring integration, and PostgreSQL-backed tests:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/provider_db
export DB_USERNAME=fixforward
export DB_PASSWORD=...
export FIXFORWARD_JWT_SECRET=...
mvn -B verify
```

The CI workflow runs Maven verification against PostgreSQL, builds the Docker image, starts the container against PostgreSQL, checks Actuator health, and runs the CI-safe Postman security smoke folder with Newman.

## Postman

Import:
- `FixForward-Provider-R2.15.postman_collection.json`
- `FixForward-Provider-Local.postman_environment.json`

The **Security smoke (CI-safe)** folder checks health, missing-token rejection, and invalid-token rejection; it is suitable for Newman in CI.

For the **Authenticated provider workflow** folder, set `accessToken` to a real Identity-issued provider JWT. Its email/subject must match the provider profile being accessed and it must contain `ROLE_PROVIDER`. Run registration once with an email belonging to that token, then the collection saves the returned provider and technician IDs for subsequent profile, service-area, technician, skill, availability, and verification requests. Use an admin token only for admin-only verification updates.

## Docker

```bash
docker build -t fixforward-provider:local .
docker run --rm -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/provider_db \
  -e DB_USERNAME=fixforward -e DB_PASSWORD=... \
  -e FIXFORWARD_JWT_SECRET=... \
  fixforward-provider:local
```

The runtime image runs as a non-root user. Provide database connectivity and secrets through environment variables or your secret manager.

## Related contract

See [docs/MATCHING_CONTRACT.md](docs/MATCHING_CONTRACT.md) for the internal Matching Service provider-read contract.


## CI runner requirements

Provider Service CI targets the FixForward self-hosted Windows x64 runner. The runner must have Java 21, Maven, Git, Node.js (installed by the workflow), and Docker Desktop configured for Linux containers. The workflow attempts to start the Docker Desktop service/application before creating PostgreSQL and Provider Service containers. If the Linux engine is unavailable, start Docker Desktop on the runner machine and rerun the workflow.


The PostgreSQL-backed `ProviderSelfIdentityApiIntegrationTest` exercises the `GET /api/providers/me` HTTP/security contract: owner-to-profile-ID mapping, customer-role denial, unlinked-provider handling, and unauthenticated rejection. It also verifies that the self-identity response does not leak provider contact or address fields.


## Identity RS256 user-token validation

The resource server accepts legacy HS256 identity tokens and, when `OAUTH2_RESOURCE_SERVER_ENABLED=true`, Identity-issued RS256 user tokens with audience `fixforward-api` and RS256 machine tokens with audience `fixforward-internal-services`. These use separate audience validators. Identity user roles are read from the signed `roles` claim; machine scopes are read only from tokens carrying `client_id` or `scope/scp` claims. Configure `IDENTITY_JWKS_URI`, `IDENTITY_ISSUER`, `OAUTH2_AUDIENCE`, and `FIXFORWARD_JWT_SECRET` for the deployment environment. The existing `GET /api/providers/me` endpoint maps the authenticated account subject (email) to its provider profile ID.
