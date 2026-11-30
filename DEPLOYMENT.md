# FixForward Provider Service Deployment Guide

## Requirements
- Java 21
- Maven 3.9+
- PostgreSQL 16
- Docker (optional)

## Environment Variables
- DB_URL
- DB_USERNAME
- DB_PASSWORD
- FIXFORWARD_JWT_SECRET

## Run Locally
```bash
mvn spring-boot:run
```

## Tests
```bash
mvn test
```

## Docker Build
```bash
docker build -t fixforward-provider:r2.16 .
```

## Docker Runtime
Supply database credentials and JWT secret through environment variables.

## Health Check
http://localhost:8080/actuator/health

## CI
Workflow: .github/workflows/provider-ci.yml
