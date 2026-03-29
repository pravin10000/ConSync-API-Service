# ConSync API Reference

**Base URL:** `http://localhost:8105/api/v1`
**Production:** `https://api.consync.io/api/v1`
**Version:** 1.2.0
**Auth:** All endpoints require `Authorization: Bearer <JWT>` unless noted.

---

## Collections Overview

### Audit Logs

| Method | Endpoint | Description | Auth | Roles |
|--------|----------|-------------|------|-------|
| `POST` | `/audit-logs` | Record an audit log entry | Bearer JWT | Any (service-to-service) |
| `GET` | `/audit-logs` | List audit logs (paginated + filtered) | Bearer JWT | `super_admin`, `admin` |
| `GET` | `/audit-logs/filters` | Get distinct filter values for dropdowns | Bearer JWT | `super_admin`, `admin` |

### Actuator (Observability)

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `GET` | `/actuator/health` | Application health status | None |
| `GET` | `/actuator/info` | Application info | None |
| `GET` | `/actuator/prometheus` | Prometheus metrics scrape | None |

---

## Audit Logs Collection

### POST `/audit-logs`

Record an immutable audit log entry. Called internally by microservices after every significant action. Append-only — no update or delete.

#### Request Body

```json
{
  "uuid": "aud-550e8400-e29b-41d4-a716-446655440000",
  "tenantId": "ten-uuid-001",
  "actor": {
    "userId": "usr-uuid-001",
    "email": "admin@company.com",
    "role": "admin",
    "ipAddress": "203.0.113.45",
    "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
    "sessionId": "sess-uuid-abc"
  },
  "target": {
    "action": "/patch",
    "displayName": "project",
    "extra": {
      "projectId": "proj-uuid-003",
      "projectName": "Mathankumar Villa"
    }
  },
  "outcome": "SUCCESS",
  "errorMessage": null,
  "createdAt": "2026-03-24T09:00:00Z",
  "service": "inventory",
  "servicePort": 3005
}
```

#### Request Fields

| Field | Type | Required | Validation |
|-------|------|----------|------------|
| `uuid` | string | Yes | Pattern: `^aud-[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$` |
| `tenantId` | string | No | nullable — omit for platform-level actions |
| `actor` | object | Yes | See Actor fields below |
| `actor.userId` | string | Yes | UUID of the acting user |
| `actor.email` | string | Yes | Valid email format |
| `actor.role` | string | Yes | Enum: `super_admin`, `admin`, `client`, `site_engineer`, `bimex` |
| `actor.ipAddress` | string | No | nullable — IPv4 or IPv6 |
| `actor.userAgent` | string | No | nullable — max 500 chars |
| `actor.sessionId` | string | No | nullable |
| `target` | object | No | nullable — omit for LOGIN / LOGOUT / platform-level actions |
| `target.action` | string | No | nullable — e.g. `/patch`, `/create`, `/get`, `/delete` |
| `target.displayName` | string | No | nullable — human-readable resource label |
| `target.extra` | object | No | nullable — max 10 keys, primitive values only |
| `outcome` | string | Yes | Enum: `SUCCESS`, `FAILURE` |
| `errorMessage` | string | No | nullable — max 1000 chars, use when `outcome` is `FAILURE` |
| `createdAt` | string (ISO 8601) | Yes | e.g. `2026-03-24T09:00:00Z` |
| `service` | string | Yes | Enum — see [Service Values](#service-values) |
| `servicePort` | integer | Yes | Range: 3001–3013 |

#### Success Response — `201 Created`

```json
{
  "success": true,
  "message": "Audit log recorded",
  "data": {
    "uuid": "aud-550e8400-e29b-41d4-a716-446655440000",
    "tenantId": "ten-uuid-001",
    "actor": {
      "userId": "usr-uuid-001",
      "email": "admin@company.com",
      "role": "admin",
      "ipAddress": "203.0.113.45",
      "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
      "sessionId": "sess-uuid-abc"
    },
    "target": {
      "action": "/patch",
      "displayName": "project",
      "extra": {
        "projectId": "proj-uuid-003",
        "projectName": "Mathankumar Villa"
      }
    },
    "outcome": "SUCCESS",
    "errorMessage": null,
    "createdAt": "2026-03-24T09:00:00Z",
    "service": "inventory",
    "servicePort": 3005
  },
  "timestamp": "2026-03-24T09:00:01Z"
}
```

#### Example — Login Event (no target)

```json
{
  "uuid": "aud-660e9500-f30c-52e5-b827-557766551111",
  "tenantId": "ten-uuid-001",
  "actor": {
    "userId": "usr-uuid-002",
    "email": "engineer@company.com",
    "role": "site_engineer",
    "ipAddress": "192.168.1.10",
    "sessionId": "sess-uuid-xyz"
  },
  "target": null,
  "outcome": "SUCCESS",
  "errorMessage": null,
  "createdAt": "2026-03-24T08:30:00Z",
  "service": "auth",
  "servicePort": 3001
}
```

#### Error Responses

| Status | Error | When |
|--------|-------|------|
| `400 Bad Request` | Validation failed | Missing required fields, invalid UUID pattern, invalid enum, invalid date format |
| `401 Unauthorized` | Unauthorized | Missing or expired JWT |
| `409 Conflict` | Record already exists | Duplicate `uuid` — entry already recorded |
| `500 Internal Server Error` | Unexpected error | Server-side failure |

##### 400 Example

```json
{
  "timestamp": "2026-03-24T09:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/audit-logs",
  "fieldErrors": [
    { "field": "uuid", "message": "must match pattern ^aud-..." },
    { "field": "actor.email", "message": "must be a well-formed email address" }
  ]
}
```

##### 409 Example

```json
{
  "timestamp": "2026-03-24T09:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Record already exists",
  "path": "/api/v1/audit-logs",
  "fieldErrors": null
}
```

---

### GET `/audit-logs`

Paginated, filterable list of audit log entries. `super_admin` sees all tenants; `admin` is scoped to their own `tenantId`.

Filter execution order: **date range → role → target → pagination**

#### Query Parameters

| Parameter | Type | Required | Default | Validation | Example |
|-----------|------|----------|---------|------------|---------|
| `fromDate` | date (string) | Yes | — | ISO date `YYYY-MM-DD` | `2026-03-01` |
| `toDate` | date (string) | Yes | — | ISO date `YYYY-MM-DD` | `2026-03-31` |
| `role` | string | No | — | Maps to `actor.role` in DB | `admin` |
| `target` | string | No | — | Maps to `target.action` in DB | `/patch` |
| `page` | integer | No | `1` | min: 1 | `2` |
| `size` | integer | No | `10` | min: 1, max: 100 | `20` |

#### Success Response — `200 OK`

```json
{
  "success": true,
  "message": null,
  "data": {
    "data": [
      {
        "uuid": "aud-550e8400-e29b-41d4-a716-446655440000",
        "tenantId": "ten-uuid-001",
        "actor": {
          "userId": "usr-uuid-001",
          "email": "admin@company.com",
          "role": "admin",
          "ipAddress": "203.0.113.45",
          "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)",
          "sessionId": "sess-uuid-abc"
        },
        "target": {
          "action": "/patch",
          "displayName": "project",
          "extra": {
            "projectId": "proj-uuid-003",
            "projectName": "Mathankumar Villa"
          }
        },
        "outcome": "SUCCESS",
        "errorMessage": null,
        "createdAt": "2026-03-24T09:00:00Z",
        "service": "inventory",
        "servicePort": 3005
      },
      {
        "uuid": "aud-660e9500-f30c-52e5-b827-557766551111",
        "tenantId": "ten-uuid-001",
        "actor": {
          "userId": "usr-uuid-002",
          "email": "engineer@company.com",
          "role": "site_engineer",
          "ipAddress": "192.168.1.10",
          "userAgent": null,
          "sessionId": "sess-uuid-xyz"
        },
        "target": null,
        "outcome": "SUCCESS",
        "errorMessage": null,
        "createdAt": "2026-03-24T08:30:00Z",
        "service": "auth",
        "servicePort": 3001
      }
    ],
    "pagination": {
      "currentPage": 1,
      "pageSize": 10,
      "totalRecords": 42,
      "totalPages": 5
    }
  },
  "timestamp": "2026-03-24T09:01:00Z"
}
```

#### Error Responses

| Status | Error | When |
|--------|-------|------|
| `400 Bad Request` | Validation failed | Missing `fromDate` or `toDate`, invalid date format |
| `401 Unauthorized` | Unauthorized | Missing or expired JWT |
| `403 Forbidden` | Access denied | Role is not `super_admin` or `admin` |
| `500 Internal Server Error` | Unexpected error | Server-side failure |

##### 400 Example — missing dates

```json
{
  "timestamp": "2026-03-24T09:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/audit-logs",
  "fieldErrors": [
    { "field": "fromDate", "message": "fromDate is required" },
    { "field": "toDate", "message": "toDate is required" }
  ]
}
```

##### 403 Example

```json
{
  "timestamp": "2026-03-24T09:00:00Z",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied",
  "path": "/api/v1/audit-logs",
  "fieldErrors": null
}
```

---

### GET `/audit-logs/filters`

Returns distinct values for each filterable dimension within the given date range. Use the response to populate filter dropdowns in the UI. All arrays contain distinct values only — no duplicates.

| Dropdown | DB field | Notes |
|----------|----------|-------|
| `roles` | `actor.role` | Distinct roles present in the date range |
| `targets` | `target.action` + `target.displayName` | Use `action` as query param; show `displayName` in UI |

#### Query Parameters

| Parameter | Type | Required | Example |
|-----------|------|----------|---------|
| `fromDate` | date (string) | Yes | `2026-03-01` |
| `toDate` | date (string) | Yes | `2026-03-31` |
| `role` | string | No | `admin` |

#### Success Response — `200 OK`

```json
{
  "success": true,
  "message": null,
  "data": {
    "roles": [
      "admin",
      "site_engineer",
      "client"
    ],
    "targets": [
      { "action": "/patch",  "displayName": "project"  },
      { "action": "/create", "displayName": "tenant"   },
      { "action": "/get",    "displayName": "user"     },
      { "action": "/delete", "displayName": "document" }
    ]
  },
  "timestamp": "2026-03-24T09:01:00Z"
}
```

#### Error Responses

| Status | Error | When |
|--------|-------|------|
| `400 Bad Request` | Validation failed | Missing `fromDate` or `toDate` |
| `401 Unauthorized` | Unauthorized | Missing or expired JWT |
| `403 Forbidden` | Access denied | Role is not `super_admin` or `admin` |
| `500 Internal Server Error` | Unexpected error | Server-side failure |

---

## Actuator Collection

No authentication required. Context path prefix (`/api/v1`) applies.

### GET `/actuator/health`

Returns application health status including MongoDB connectivity.

#### Response — `200 OK`

```json
{
  "status": "UP",
  "components": {
    "mongo": {
      "status": "UP",
      "details": { "version": "7.0.x" }
    },
    "diskSpace": {
      "status": "UP",
      "details": { "total": 499963174912, "free": 300000000000, "threshold": 10485760 }
    }
  }
}
```

### GET `/actuator/info`

Returns application metadata.

### GET `/actuator/prometheus`

Returns all application metrics in Prometheus text format for scraping.

```
# HELP jvm_memory_used_bytes The amount of used memory
# TYPE jvm_memory_used_bytes gauge
jvm_memory_used_bytes{area="heap",id="G1 Eden Space",} 1.048576E7
...
```

---

## Reference

### Service Values

| Service | Port |
|---------|------|
| `auth` | 3001 |
| `user` | 3002 |
| `tenant` | 3003 |
| `project` | 3004 |
| `inventory` | 3005 |
| `payment` | 3006 |
| `progress` | 3007 |
| `media` | 3008 |
| `chat` | 3009 |
| `notification` | 3010 |
| `document` | 3011 |
| `bimex` | 3012 |
| `scheduling` | 3013 |

### Role Values

| Role | Description |
|------|-------------|
| `super_admin` | Platform-level, sees all tenants |
| `admin` | Tenant-scoped admin |
| `client` | End client user |
| `site_engineer` | On-site engineer |
| `bimex` | BIM/external integration user |

### Outcome Values

| Value | Description |
|-------|-------------|
| `SUCCESS` | Action completed successfully |
| `FAILURE` | Action failed — include `errorMessage` |

### Standard Error Shape

All error responses share this structure:

```json
{
  "timestamp": "2026-03-24T09:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/audit-logs",
  "fieldErrors": [
    { "field": "fieldName", "message": "error detail" }
  ]
}
```

`fieldErrors` is `null` for non-validation errors (401, 403, 409, 500).

### Standard Success Shape

All success responses share this structure:

```json
{
  "success": true,
  "message": "optional message or null",
  "data": { },
  "timestamp": "2026-03-24T09:00:01Z"
}
```
