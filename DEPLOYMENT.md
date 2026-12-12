# FixForward Provider Service - Local Runtime and Deployment

## Prerequisites

- Java 21 and Maven 3.9+ for local development
- PostgreSQL 16
- Docker Engine for container builds
- Identity issuer/JWKS URL and application secrets for the relevant runtime

## Required environment

| Variable | Required | Description |
|---|---|---|
| `DB_URL` | Yes | PostgreSQL JDBC URL |
| `DB_USERNAME` | Yes | PostgreSQL username |
| `DB_PASSWORD` | Yes | PostgreSQL password |
| `FIXFORWARD_JWT_SECRET` | Yes | Base64-encoded HS256 compatibility key (minimum 32 decoded bytes) |
| `OAUTH2_RESOURCE_SERVER_ENABLED` | For service-to-service calls | Enables Identity RS256 token validation |
| `IDENTITY_JWKS_URI` | When OAuth2 enabled | Identity JWKS endpoint |
| `IDENTITY_ISSUER` | When OAuth2 enabled | Expected token issuer |
| `OAUTH2_AUDIENCE` | When OAuth2 enabled | Expected service-token audience |

Supply secrets from a secret manager or environment injection. Do not commit real values or put them in Docker image layers.

## Local run

Create the PostgreSQL database, export the variables above, then run:

```bash
mvn spring-boot:run
```

Flyway applies versioned migrations at startup. Hibernate validates the schema; it does not create or modify tables.

## Tests

Run the complete Maven verification lifecycle:

```bash
mvn -B verify
```

The database-backed integration tests require PostgreSQL and the same database environment variables. The normal CI workflow provisions PostgreSQL automatically.

## Docker

Build:

```bash
docker build --pull -t fixforward-provider:local .
```

Run:

```bash
docker run --rm --name fixforward-provider \
  -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/provider_db \
  -e DB_USERNAME=fixforward \
  -e DB_PASSWORD="$DB_PASSWORD" \
  -e FIXFORWARD_JWT_SECRET="$FIXFORWARD_JWT_SECRET" \
  -e OAUTH2_RESOURCE_SERVER_ENABLED=false \
  fixforward-provider:local
```

The runtime container uses a non-root user. Ensure the database host is reachable from the container; replace `host.docker.internal` with the database service name when using a shared Docker network.

## Health and smoke checks

- Health endpoint: `GET http://localhost:8080/actuator/health`
- Postman collection: `FixForward-Provider-R2.15.postman_collection.json`
- Environment: `FixForward-Provider-Local.postman_environment.json`

The CI-safe Postman folder checks health and authentication rejection behavior. The authenticated provider workflow requires a real Identity provider token and a matching provider email; see the README for setup.

## GitHub Actions

Workflow: `.github/workflows/provider-ci.yml`

The standard pipeline:
1. Runs Maven unit and PostgreSQL-backed integration tests with `mvn verify`.
2. Builds the Docker image.
3. Starts the image against PostgreSQL and waits for Actuator health to report UP.
4. Runs the CI-safe Postman collection through Newman.

The optional `workflow_dispatch` Identity acceptance job requires the repository secrets `FIXFORWARD_IDENTITY_BASE_URL`, `FIXFORWARD_IDENTITY_CLIENT_ID`, `FIXFORWARD_IDENTITY_CLIENT_SECRET`, `FIXFORWARD_IDENTITY_ISSUER`, and `FIXFORWARD_IDENTITY_JWKS_URI`. It obtains a real client-credentials token and verifies the Provider matching read API against persisted PostgreSQL fixtures.
