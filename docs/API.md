# ConSync API Reference

**Base URL:** `http://localhost:8105/api/v1`
**Auth:** Bearer JWT in `Authorization` header
**Content-Type:** `application/json`

---

## Quick Links

| Resource | URL |
|---|---|
| Swagger UI | `http://localhost:8105/api/v1/swagger-ui` |
| OpenAPI JSON | `http://localhost:8105/api/v1/api-docs` |
| Health Check | `http://localhost:8105/api/v1/actuator/health` |

---

## Authentication

All endpoints except those listed under **Public** require a valid JWT token.

```
Authorization: Bearer <token>
```

Token lifetime: **24 hours** (configurable via `jwt.expiration-ms`)

---

## Public Endpoints (No Auth Required)

| Method | Path | Description |
|---|---|---|
| `GET` | `/actuator/**` | Spring Boot actuator endpoints |
| `GET` | `/swagger-ui/**` | Swagger UI |
| `GET` | `/api-docs/**` | OpenAPI specification |
| `ANY` | `/auth/**` | Authentication (login, register — to be implemented) |

---

## Actuator Endpoints

### GET /actuator/health

Returns application and dependency health status.

**Response `200 OK`:**
```json
{
  "status": "UP",
  "components": {
    "minio": {
      "status": "UP",
      "details": { "bucket": "consync-dev" }
    },
    "mongo": { "status": "UP" },
    "diskSpace": { "status": "UP" }
  }
}
```

### GET /actuator/info

Returns application metadata.

---

## Standard Response Envelope

All API responses are wrapped in a consistent envelope:

```json
{
  "success": true,
  "message": "Optional message",
  "data": { },
  "timestamp": "2026-03-28T11:35:31"
}
```

### Error Response

```json
{
  "timestamp": "2026-03-28T11:35:31",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/some-endpoint",
  "fieldErrors": [
    { "field": "email", "message": "must not be blank" }
  ]
}
```

### HTTP Status Codes

| Status | Meaning |
|---|---|
| `200` | OK |
| `201` | Created |
| `400` | Validation error |
| `401` | Missing or invalid JWT |
| `403` | Insufficient permissions |
| `404` | Resource not found |
| `405` | Method not allowed |
| `409` | Duplicate key (MongoDB conflict) |
| `422` | Business logic error |
| `500` | Internal server error |

---

## Audit Log API

> Defined in `src/main/resources/schemas/auditLog/audit-log-api-specification.yaml`

### POST /audit-logs

Record an audit log entry. Append-only — no updates or deletes.

**Auth:** Required (any role)

**Request Body:**
```json
{
  "uuid": "aud-550e8400-e29b-41d4-a716-446655440000",
  "tenantId": "550e8400-e29b-41d4-a716-446655440000",
  "actor": {
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "role": "admin",
    "ipAddress": "192.168.1.1",
    "userAgent": "Mozilla/5.0",
    "sessionId": "sess_abc123"
  },
  "target": {
    "action": "/patch",
    "displayName": "project",
    "extra": { "projectId": "proj_001" }
  },
  "outcome": "SUCCESS",
  "errorMessage": null,
  "createdAt": "2026-03-28T11:35:31Z",
  "service": "project",
  "servicePort": 3005
}
```

| Field | Type | Required | Notes |
|---|---|---|---|
| `uuid` | string | Yes | Prefix `aud-` + UUID v4 |
| `tenantId` | string | No | Tenant UUID |
| `actor.userId` | string | Yes | UUID |
| `actor.email` | string | Yes | Valid email |
| `actor.role` | enum | Yes | `super_admin`, `admin`, `client`, `site_engineer`, `bimex` |
| `actor.ipAddress` | string | No | IPv4 or IPv6 |
| `target.action` | string | No | HTTP verb or path segment |
| `target.extra` | object | No | Max 10 keys |
| `outcome` | enum | Yes | `SUCCESS` or `FAILURE` |
| `createdAt` | string | Yes | ISO 8601 |
| `service` | enum | Yes | See service list below |
| `servicePort` | integer | Yes | 3001–3013 |

**Service values:** `auth`, `user`, `tenant`, `project`, `inventory`, `payment`, `progress`, `media`, `chat`, `notification`, `document`, `bimex`, `scheduling`

**Response `201 Created`:**
```json
{
  "success": true,
  "message": "Audit log recorded",
  "data": { /* AuditLog object */ },
  "timestamp": "2026-03-28T11:35:31"
}
```

**Error responses:** `400` (validation), `401` (no token), `409` (duplicate uuid)

---

### GET /audit-logs

List audit logs with pagination and filtering.

**Auth:** Required — `admin` or `super_admin` only

**Query Parameters:**

| Parameter | Type | Required | Default | Description |
|---|---|---|---|---|
| `fromDate` | date | Yes | — | Start date `YYYY-MM-DD` |
| `toDate` | date | Yes | — | End date `YYYY-MM-DD` |
| `role` | string | No | — | Filter by actor role |
| `target` | string | No | — | Filter by target action |
| `page` | integer | No | `1` | Page number (1-based) |
| `size` | integer | No | `10` | Records per page (max 100) |

**Example:**
```
GET /api/v1/audit-logs?fromDate=2026-03-01&toDate=2026-03-28&role=admin&page=1&size=20
Authorization: Bearer <token>
```

**Response `200 OK`:**
```json
{
  "success": true,
  "data": {
    "data": [ /* array of AuditLog */ ],
    "pagination": {
      "page": 1,
      "size": 20,
      "totalElements": 150,
      "totalPages": 8
    }
  },
  "timestamp": "2026-03-28T11:35:31"
}
```

---

### GET /audit-logs/filters

Get distinct filter values for building dropdown UI.

**Auth:** Required — `admin` or `super_admin` only

**Query Parameters:**

| Parameter | Type | Required | Description |
|---|---|---|---|
| `fromDate` | date | Yes | Start date `YYYY-MM-DD` |
| `toDate` | date | Yes | End date `YYYY-MM-DD` |
| `role` | string | No | Scope results to a specific role |

**Example:**
```
GET /api/v1/audit-logs/filters?fromDate=2026-03-01&toDate=2026-03-28
Authorization: Bearer <token>
```

**Response `200 OK`:**
```json
{
  "success": true,
  "data": {
    "roles": ["admin", "client", "site_engineer"],
    "targets": [
      { "action": "/patch", "displayName": "project" },
      { "action": "/delete", "displayName": "user" }
    ]
  },
  "timestamp": "2026-03-28T11:35:31"
}
```

---

## CORS

| Setting | Value |
|---|---|
| Allowed origins | Configured via `allowed.origins` (default: `http://localhost:3000`) |
| Allowed methods | `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS` |
| Allowed headers | All (`*`) |
| Allow credentials | `true` |
| Max age | 3600 seconds |

---

## Data Retention

Audit log records are automatically deleted after **365 days** via a MongoDB TTL index on `createdAt`.
