# Identity API Documentation

Comprehensive guide to the Authentication, User Management, and Session APIs.

---

## Overview

The Identity API handles:
- User registration and login
- JWT authentication tokens
- Password management
- Email verification
- Session management
- User profiles and account settings

**Base URL:** `http://localhost:8081`

**Authentication:** Bearer token in `Authorization` header

---

## Authentication

### Register User

Creates a new user account with email and password.

**Endpoint:**
```
POST /api/v1/auth/register
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "securePassword123",
  "username": "john_doe"
}
```

**Response:** `201 Created`
```json
{
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "email": "user@example.com",
  "username": "john_doe",
  "accessToken": "eyJhbGc...",
  "refreshToken": "eyJhbGc...",
  "expiresIn": 3600
}
```

**Errors:**
- `400 Bad Request` - Invalid input or email already exists
- `409 Conflict` - Email already registered

---

### Login

Authenticates a user and returns access/refresh tokens.

**Endpoint:**
```
POST /api/v1/auth/login
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "securePassword123"
}
```

**Response:** `200 OK`
```json
{
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "accessToken": "eyJhbGc...",
  "refreshToken": "eyJhbGc...",
  "expiresIn": 3600
}
```

**Errors:**
- `401 Unauthorized` - Invalid email or password
- `404 Not Found` - User not found

---

### Refresh Token

Exchanges a refresh token for new access/refresh tokens.

**Endpoint:**
```
POST /api/v1/auth/refresh
```

**Request Body:**
```json
{
  "refreshToken": "eyJhbGc..."
}
```

**Response:** `200 OK`
```json
{
  "accessToken": "eyJhbGc...",
  "refreshToken": "eyJhbGc...",
  "expiresIn": 3600
}
```

**Errors:**
- `401 Unauthorized` - Invalid or expired refresh token

---

### Verify Email

Confirms email ownership via verification code.

**Endpoint:**
```
POST /api/v1/auth/verify-email
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "verificationCode": "123456"
}
```

**Response:** `200 OK`
```json
{
  "message": "Email verified successfully",
  "verified": true
}
```

---

### Resend Verification Email

Resends verification code to user's email.

**Endpoint:**
```
POST /api/v1/auth/resend-verification
```

**Request Body:**
```json
{
  "email": "user@example.com"
}
```

**Response:** `200 OK`
```json
{
  "message": "Verification email sent"
}
```

---

## Password Management

### Reset Password (Request)

Initiates password reset flow by sending reset link to email.

**Endpoint:**
```
POST /api/v1/auth/password-reset
```

**Request Body:**
```json
{
  "email": "user@example.com"
}
```

**Response:** `200 OK`
```json
{
  "message": "Password reset link sent to email"
}
```

---

### Reset Password (Confirm)

Sets new password using reset token.

**Endpoint:**
```
POST /api/v1/auth/password-reset/confirm
```

**Request Body:**
```json
{
  "token": "reset-token-from-email",
  "newPassword": "newSecurePassword123"
}
```

**Response:** `200 OK`
```json
{
  "message": "Password reset successfully"
}
```

---

## Sessions

### Get Active Sessions

Lists all active sessions for the current user.

**Endpoint:**
```
GET /api/v1/auth/sessions
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "sessionId": "session-123",
      "deviceInfo": "Chrome on Windows",
      "ipAddress": "192.168.1.100",
      "createdAt": "2024-06-15T10:30:00Z",
      "lastActivityAt": "2024-06-16T14:22:00Z",
      "isCurrent": true
    }
  ],
  "totalElements": 3,
  "page": 0,
  "size": 20
}
```

---

### Logout Session

Invalidates a specific session.

**Endpoint:**
```
POST /api/v1/auth/sessions/{sessionId}/logout
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "message": "Session logged out"
}
```

---

### Logout All Sessions

Invalidates all sessions for the user.

**Endpoint:**
```
POST /api/v1/auth/logout-all
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "message": "All sessions logged out"
}
```

---

## User Profiles

### Get Current User Profile

Retrieves the authenticated user's profile.

**Endpoint:**
```
GET /api/v1/users/me
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "email": "user@example.com",
  "username": "john_doe",
  "displayName": "John Doe",
  "bio": "Software engineer",
  "avatarUrl": "https://...",
  "emailVerified": true,
  "createdAt": "2024-06-01T10:00:00Z"
}
```

---

### Get User Profile by ID

Retrieves a specific user's public profile.

**Endpoint:**
```
GET /api/v1/users/{userId}
```

**Response:** `200 OK`
```json
{
  "userId": "user-456",
  "username": "john_doe",
  "displayName": "John Doe",
  "bio": "Software engineer",
  "avatarUrl": "https://...",
  "createdAt": "2024-06-01T10:00:00Z"
}
```

**Note:** Hides email and other private fields for non-authenticated requests.

---

### Update User Profile

Updates the current user's profile information.

**Endpoint:**
```
PUT /api/v1/users/me
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "displayName": "John Smith",
  "bio": "Senior Software Engineer",
  "avatarUrl": "https://example.com/avatar.jpg"
}
```

**Response:** `200 OK`
```json
{
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "username": "john_doe",
  "displayName": "John Smith",
  "bio": "Senior Software Engineer",
  "avatarUrl": "https://example.com/avatar.jpg",
  "emailVerified": true,
  "createdAt": "2024-06-01T10:00:00Z"
}
```

---

## Common Response Codes

| Code | Meaning |
|------|---------|
| `200` | Success |
| `201` | Resource created |
| `400` | Bad request (invalid input) |
| `401` | Unauthorized (invalid token) |
| `403` | Forbidden (insufficient permissions) |
| `404` | Resource not found |
| `409` | Conflict (resource already exists) |
| `500` | Server error |

---

## Token Format

Access tokens are JWT tokens with:

```
{
  "sub": "user-id",
  "email": "user@example.com",
  "username": "john_doe",
  "iat": 1623859200,
  "exp": 1623862800
}
```

Token lifespan: **1 hour**  
Refresh token lifespan: **7 days**

---

## Implementation Notes

- All timestamps are in ISO 8601 format with UTC timezone
- Passwords must be at least 8 characters
- Email addresses are case-insensitive and must be unique
- Tokens are sent in responses; store securely (httpOnly cookies recommended)
- All endpoints except `/register` and `/login` require authentication

---

## Error Response Format

```json
{
  "error": "INVALID_CREDENTIALS",
  "message": "Email or password is incorrect",
  "timestamp": "2024-06-16T14:30:00Z",
  "path": "/api/v1/auth/login"
}
```

---

## Testing

**Using curl:**

```bash
# Register
curl -X POST http://localhost:8081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Password123","username":"testuser"}'

# Login
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"Password123"}'

# Get profile (with token)
curl -X GET http://localhost:8081/api/v1/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

---

## See Also

- [Social API](social-api.md) — Friend requests, blocking, user search
- [Communication API](communication-api.md) — Messages, conversations, presence
- [API Overview](../api/) — All available endpoints
