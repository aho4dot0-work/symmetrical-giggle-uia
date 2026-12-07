# API Documentation Index

Complete REST API reference for the Chat App organized by bounded context.

---

## API Overview

The Chat App provides a comprehensive REST API with three main domains:

| Domain | Base Path | Purpose |
|--------|-----------|---------|
| **Identity** | `/api/v1/auth/` `/api/v1/users/` | User management & authentication |
| **Social** | `/api/v1/social/` | Relationships & discovery |
| **Communication** | `/api/v1/communication/` | Messaging & presence |

---

## Base URL

```
http://localhost:8081
```

## Authentication

All endpoints except `/register` and `/login` require JWT authentication:

```
Authorization: Bearer {access_token}
```

Tokens are obtained from:
- `POST /api/v1/auth/register` — Create new account
- `POST /api/v1/auth/login` — Authenticate with credentials

---

## Response Format

### Success Response

```json
{
  "status": 200,
  "data": { /* response data */ },
  "timestamp": "2024-06-16T14:30:00Z"
}
```

### Error Response

```json
{
  "error": "ERROR_CODE",
  "message": "Human-readable error description",
  "timestamp": "2024-06-16T14:30:00Z",
  "path": "/api/v1/auth/login"
}
```

---

## Identity API

User registration, login, profiles, and sessions.

**Base Path:** `/api/v1/auth/` and `/api/v1/users/`

### Quick Reference

| Method | Endpoint | Purpose |
|--------|----------|---------|
| **POST** | `/auth/register` | Register new user |
| **POST** | `/auth/login` | Login |
| **POST** | `/auth/refresh` | Refresh token |
| **POST** | `/auth/verify-email` | Verify email |
| **POST** | `/auth/resend-verification` | Resend verification email |
| **POST** | `/auth/password-reset` | Request password reset |
| **POST** | `/auth/password-reset/confirm` | Complete password reset |
| **GET** | `/auth/sessions` | List active sessions |
| **POST** | `/auth/sessions/{id}/logout` | Logout session |
| **POST** | `/auth/logout-all` | Logout all sessions |
| **GET** | `/users/me` | Get current user profile |
| **GET** | `/users/{id}` | Get user profile |
| **PUT** | `/users/me` | Update user profile |

**Full Documentation:** [Identity API](identity-api.md)

---

## Social API

User discovery, friend requests, blocking, and muting.

**Base Path:** `/api/v1/social/`

### Quick Reference

| Method | Endpoint | Purpose |
|--------|----------|---------|
| **GET** | `/search` | Search users |
| **POST** | `/friend-requests` | Send friend request |
| **GET** | `/friend-requests` | Get pending requests |
| **POST** | `/friend-requests/{id}/accept` | Accept request |
| **POST** | `/friend-requests/{id}/reject` | Reject request |
| **DELETE** | `/friend-requests/{id}` | Cancel request |
| **GET** | `/friends` | List friends |
| **DELETE** | `/friends/{id}` | Remove friend |
| **GET** | `/friends/{id}/mutual` | Get mutual friends |
| **POST** | `/blocks` | Block user |
| **DELETE** | `/blocks/{id}` | Unblock user |
| **GET** | `/blocks` | List blocked users |
| **POST** | `/mutes` | Mute user |
| **DELETE** | `/mutes/{id}` | Unmute user |
| **GET** | `/mutes` | List muted users |

**Full Documentation:** [Social API](./social-api.md)

---

## Communication API

Conversations, messaging, and presence.

**Base Path:** `/api/v1/communication/`

### Quick Reference

| Method | Endpoint | Purpose |
|--------|----------|---------|
| **POST** | `/conversations` | Create direct conversation |
| **POST** | `/conversations/groups` | Create group |
| **GET** | `/conversations` | List conversations |
| **GET** | `/conversations/{id}` | Get conversation details |
| **DELETE** | `/conversations/{id}` | Leave/delete conversation |
| **PUT** | `/conversations/{id}` | Update group |
| **POST** | `/conversations/{id}/messages` | Send message |
| **GET** | `/conversations/{id}/messages` | Get messages |
| **PUT** | `/conversations/{id}/messages/{mid}` | Edit message |
| **DELETE** | `/conversations/{id}/messages/{mid}` | Delete message |
| **POST** | `/conversations/{id}/messages/read` | Mark messages read |
| **GET** | `/conversations/{id}/messages/{mid}/delivery` | Get delivery status |
| **PUT** | `/presence` | Update presence status |
| **GET** | `/presence/{id}` | Get user presence |
| **POST** | `/presence/batch` | Get multiple presences |

**Full Documentation:** [Communication API](./communication-api.md)

---

## Status Codes

| Code | Meaning | Example |
|------|---------|---------|
| **200** | OK - Request succeeded | GET /users/me |
| **201** | Created - Resource created | POST /auth/register |
| **204** | No Content - Success, no response | DELETE /friends/{id} |
| **400** | Bad Request - Invalid input | POST /auth/login with bad data |
| **401** | Unauthorized - Invalid token | Missing or expired token |
| **403** | Forbidden - No permission | Try to access another user's data |
| **404** | Not Found - Resource doesn't exist | GET /users/nonexistent-id |
| **409** | Conflict - State error | POST friend request to existing friend |
| **500** | Server Error - Internal error | Database connection failure |

---

## Common Patterns

### Pagination

Many list endpoints support pagination:

```
GET /api/v1/social/search?query=john&page=0&size=20
```

Response:
```json
{
  "content": [ /* results */ ],
  "totalElements": 150,
  "page": 0,
  "size": 20,
  "totalPages": 8
}
```

### Error Responses

All errors include details:

```json
{
  "error": "INVALID_CREDENTIALS",
  "message": "Email or password is incorrect",
  "timestamp": "2024-06-16T14:30:00Z",
  "path": "/api/v1/auth/login"
}
```

---

## Testing API Endpoints

### Using curl

```bash
# Register
curl -X POST http://localhost:8081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Password123","username":"testuser"}'

# Login
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Password123"}'

# With token
curl -X GET http://localhost:8081/api/v1/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### Using Postman

1. Open http://localhost:8081/swagger-ui/index.html
2. Interactive API explorer appears
3. Click "Try it out" on any endpoint
4. Fill in parameters
5. Click "Execute"

### Using HTTP Client (VS Code)

Create `requests.http`:

```http
### Register user
POST http://localhost:8081/api/v1/auth/register
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "Password123",
  "username": "testuser"
}

### Login
POST http://localhost:8081/api/v1/auth/login
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "Password123"
}
```

---

## Service Ports & Endpoints

| Service | Port | URL |
|---------|------|-----|
| **Backend API** | 8081 | http://localhost:8081 |
| **Swagger UI** | 8081 | http://localhost:8081/swagger-ui/index.html |
| **Health Check** | 8081 | http://localhost:8081/actuator/health |
| **PostgreSQL** | 5432 | localhost:5432 |
| **Redis** | 6379 | localhost:6379 |
| **RabbitMQ AMQP** | 5672 | localhost:5672 |
| **RabbitMQ UI** | 15672 | http://localhost:15672 |
| **Elasticsearch** | 9200 | http://localhost:9200 |

---

## API Documentation Tools

### Interactive Documentation

When backend is running, visit:
```
http://localhost:8081/swagger-ui/index.html
```

This provides:
- Browse all endpoints
- View request/response schemas
- Try endpoints interactively
- View error codes
- Download OpenAPI spec

### OpenAPI Specification

Get the raw OpenAPI spec:

```
GET /v3/api-docs
```

Use with Postman, Insomnia, or other tools:
- Import: `http://localhost:8081/v3/api-docs`

---

## Rate Limiting

Currently: **Not implemented** (planned for production)

Future: 100 requests/minute per IP

---

## Versioning

API uses URL versioning:
- Current: `/api/v1/`
- Future versions: `/api/v2/`, etc.

---

## See Also

- [Identity API Details](identity-api.md)
- [Social API Details](social-api.md)
- [Communication API Details](communication-api.md)
- [Architecture Overview](../architecture/overview.md)
- [Development Guide](../development/scripts.md)
