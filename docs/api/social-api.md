# Social API Documentation

Guide to user search, friendship, blocking, and muting APIs.

---

## Overview

The Social API provides features for:
- Discovering users
- Managing friend relationships
- Blocking and muting users
- Mutual friend discovery
- User search with pagination

**Base URL:** `http://localhost:8081`

**Authentication:** Required for all endpoints (Bearer token in `Authorization` header)

---

## User Search

### Search Users

Finds users by username, display name, or email (partial matching supported).

**Endpoint:**
```
GET /api/v1/social/search?query=john&page=0&size=20
```

**Query Parameters:**
- `query` (required) - Search term (minimum 2 characters)
- `page` (optional) - Page number, default 0
- `size` (optional) - Results per page, default 20

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "userId": "user-456",
      "username": "john_doe",
      "displayName": "John Doe",
      "avatarUrl": "https://...",
      "isFriend": false,
      "friendshipStatus": null,
      "isBlocked": false,
      "isMuted": false
    },
    {
      "userId": "user-789",
      "username": "john_smith",
      "displayName": "John Smith",
      "avatarUrl": "https://...",
      "isFriend": true,
      "friendshipStatus": "FRIEND",
      "isBlocked": false,
      "isMuted": false
    }
  ],
  "totalElements": 45,
  "page": 0,
  "size": 20,
  "totalPages": 3
}
```

**Errors:**
- `400 Bad Request` - Query too short
- `401 Unauthorized` - Invalid token

---

## Friendship Management

### Send Friend Request

Initiates a friend request to another user.

**Endpoint:**
```
POST /api/v1/social/friend-requests
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "recipientId": "user-456"
}
```

**Response:** `201 Created`
```json
{
  "requestId": "req-123",
  "senderId": "user-123",
  "recipientId": "user-456",
  "status": "PENDING",
  "createdAt": "2024-06-16T10:30:00Z"
}
```

**Errors:**
- `400 Bad Request` - Cannot send request to yourself
- `409 Conflict` - Request already sent or user is already a friend

---

### List Pending Friend Requests

Retrieves all pending friend requests for the current user.

**Endpoint:**
```
GET /api/v1/social/friend-requests?page=0&size=20
```

**Query Parameters:**
- `page` (optional) - Page number, default 0
- `size` (optional) - Results per page, default 20

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "requestId": "req-123",
      "senderId": "user-456",
      "senderUsername": "john_doe",
      "senderDisplayName": "John Doe",
      "senderAvatarUrl": "https://...",
      "status": "PENDING",
      "createdAt": "2024-06-15T14:22:00Z"
    }
  ],
  "totalElements": 3,
  "page": 0,
  "size": 20,
  "totalPages": 1
}
```

---

### Accept Friend Request

Accepts a pending friend request.

**Endpoint:**
```
POST /api/v1/social/friend-requests/{requestId}/accept
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "requestId": "req-123",
  "status": "ACCEPTED",
  "acceptedAt": "2024-06-16T10:35:00Z"
}
```

---

### Reject Friend Request

Rejects a pending friend request.

**Endpoint:**
```
POST /api/v1/social/friend-requests/{requestId}/reject
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "requestId": "req-123",
  "status": "REJECTED",
  "rejectedAt": "2024-06-16T10:35:00Z"
}
```

---

### Cancel Friend Request

Cancels an outgoing friend request.

**Endpoint:**
```
DELETE /api/v1/social/friend-requests/{requestId}
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `204 No Content`

---

### List Friends

Retrieves all friends of the current user.

**Endpoint:**
```
GET /api/v1/social/friends?page=0&size=20
```

**Query Parameters:**
- `page` (optional) - Page number, default 0
- `size` (optional) - Results per page, default 20

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "friendshipId": "fs-123",
      "userId": "user-456",
      "username": "john_doe",
      "displayName": "John Doe",
      "avatarUrl": "https://...",
      "becameFriendAt": "2024-06-01T10:00:00Z"
    }
  ],
  "totalElements": 5,
  "page": 0,
  "size": 20,
  "totalPages": 1
}
```

---

### Remove Friend

Removes a friend from your friends list.

**Endpoint:**
```
DELETE /api/v1/social/friends/{friendId}
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `204 No Content`

---

### Get Mutual Friends

Lists mutual friends between you and another user.

**Endpoint:**
```
GET /api/v1/social/friends/{userId}/mutual?page=0&size=20
```

**Query Parameters:**
- `page` (optional) - Page number, default 0
- `size` (optional) - Results per page, default 20

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "userId": "user-789",
      "username": "jane_smith",
      "displayName": "Jane Smith",
      "avatarUrl": "https://..."
    }
  ],
  "totalElements": 2,
  "page": 0,
  "size": 20,
  "totalPages": 1
}
```

---

## Blocking Users

### Block User

Prevents a user from contacting you or seeing your profile.

**Endpoint:**
```
POST /api/v1/social/blocks
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "targetUserId": "user-456"
}
```

**Response:** `201 Created`
```json
{
  "blockId": "block-123",
  "blockerId": "user-123",
  "targetUserId": "user-456",
  "targetUsername": "john_doe",
  "targetDisplayName": "John Doe",
  "blockedAt": "2024-06-16T10:40:00Z"
}
```

**Errors:**
- `400 Bad Request` - Cannot block yourself
- `409 Conflict` - User already blocked

---

### Unblock User

Removes a user from your blocked list.

**Endpoint:**
```
DELETE /api/v1/social/blocks/{blockId}
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `204 No Content`

---

### List Blocked Users

Lists all users you have blocked.

**Endpoint:**
```
GET /api/v1/social/blocks?page=0&size=20
```

**Query Parameters:**
- `page` (optional) - Page number, default 0
- `size` (optional) - Results per page, default 20

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "blockId": "block-123",
      "targetUserId": "user-456",
      "targetUsername": "john_doe",
      "targetDisplayName": "John Doe",
      "targetAvatarUrl": "https://...",
      "blockedAt": "2024-06-16T10:40:00Z"
    }
  ],
  "totalElements": 2,
  "page": 0,
  "size": 20,
  "totalPages": 1
}
```

---

## Muting Users

### Mute User

Silences notifications from a user without blocking them.

**Endpoint:**
```
POST /api/v1/social/mutes
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "targetUserId": "user-456"
}
```

**Response:** `201 Created`
```json
{
  "muteId": "mute-123",
  "muterId": "user-123",
  "targetUserId": "user-456",
  "targetUsername": "john_doe",
  "targetDisplayName": "John Doe",
  "mutedAt": "2024-06-16T10:45:00Z"
}
```

---

### Unmute User

Removes a user from your muted list.

**Endpoint:**
```
DELETE /api/v1/social/mutes/{muteId}
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `204 No Content`

---

### List Muted Users

Lists all users you have muted.

**Endpoint:**
```
GET /api/v1/social/mutes?page=0&size=20
```

**Query Parameters:**
- `page` (optional) - Page number, default 0
- `size` (optional) - Results per page, default 20

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "muteId": "mute-123",
      "targetUserId": "user-456",
      "targetUsername": "john_doe",
      "targetDisplayName": "John Doe",
      "targetAvatarUrl": "https://...",
      "mutedAt": "2024-06-16T10:45:00Z"
    }
  ],
  "totalElements": 1,
  "page": 0,
  "size": 20,
  "totalPages": 1
}
```

---

## Common Response Codes

| Code | Meaning |
|------|---------|
| `200` | Success |
| `201` | Resource created |
| `204` | No content (success, empty response) |
| `400` | Bad request (invalid input) |
| `401` | Unauthorized (invalid token) |
| `404` | Resource not found |
| `409` | Conflict (state error) |
| `500` | Server error |

---

## Friendship Status Values

- `PENDING` - Awaiting response
- `ACCEPTED` - Both users are friends
- `REJECTED` - Request was rejected
- `BLOCKED` - User is blocked

---

## Implementation Notes

- All timestamps are in ISO 8601 format with UTC timezone
- Search is case-insensitive
- Pagination uses 0-based indexing
- Blocked users cannot interact with you
- Muted users can interact, but notifications are suppressed
- Relationships are automatically updated (e.g., removing friend also removes pending requests)

---

## Testing

**Using curl:**

```bash
# Search users
curl -X GET 'http://localhost:8081/api/v1/social/search?query=john' \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"

# Send friend request
curl -X POST http://localhost:8081/api/v1/social/friend-requests \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"recipientId":"user-456"}'

# List friends
curl -X GET http://localhost:8081/api/v1/social/friends \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"

# Block user
curl -X POST http://localhost:8081/api/v1/social/blocks \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"targetUserId":"user-456"}'
```

---

## See Also

- [Identity API](identity-api.md) — User registration, login, profiles
- [Communication API](communication-api.md) — Messages and conversations
- [API Overview](../api/) — All available endpoints
