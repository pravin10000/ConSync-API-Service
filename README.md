# ConSync

Sports management and live platform backend.

## Stack

- Java 17 | Spring Boot 3.2 | MongoDB | Redis | MinIO

## Setup

1. Clone repo
2. Copy `secret.yaml` template into `src/main/resources/` and fill in your values
3. Run: `mvn spotless:apply`
4. Run: `mvn spring-boot:run`

## URLs (local)

| Resource  | URL                                              |
|-----------|--------------------------------------------------|
| Swagger   | http://localhost:8105/api/v1/swagger-ui          |
| API Docs  | http://localhost:8105/api/v1/api-docs            |
| Health    | http://localhost:8105/api/v1/actuator/health     |
| Metrics   | http://localhost:8105/api/v1/actuator/prometheus |

## ⚠️ Important

`secret.yaml` is in `.gitignore` — **NEVER commit it**.
