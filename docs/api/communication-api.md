# Communication API Documentation

Guide to conversations, messaging, and presence APIs.

---

## Overview

The Communication API provides:
- One-on-one and group conversations
- Real-time messaging with edit/delete
- Message delivery status tracking
- User presence tracking (online/away/offline)
- Conversation management

**Base URL:** `http://localhost:8081`

**Authentication:** Required for all endpoints (Bearer token in `Authorization` header)

---

## Conversations

### Create One-on-One Conversation

Starts or retrieves a conversation with another user.

**Endpoint:**
```
POST /api/v1/communication/conversations
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "participantId": "user-456",
  "type": "DIRECT"
}
```

**Response:** `201 Created` or `200 OK` (if exists)
```json
{
  "conversationId": "conv-123",
  "type": "DIRECT",
  "participantIds": ["user-123", "user-456"],
  "displayName": "John Doe",
  "avatarUrl": "https://...",
  "lastMessage": {
    "messageId": "msg-789",
    "senderId": "user-456",
    "content": "Hey there!",
    "sentAt": "2024-06-16T10:50:00Z"
  },
  "unreadCount": 1,
  "createdAt": "2024-06-01T10:00:00Z",
  "updatedAt": "2024-06-16T10:50:00Z"
}
```

---

### Create Group Conversation

Creates a group conversation with multiple participants.

**Endpoint:**
```
POST /api/v1/communication/conversations/groups
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "groupName": "Dev Team",
  "description": "Backend development team",
  "participantIds": ["user-456", "user-789", "user-101"]
}
```

**Response:** `201 Created`
```json
{
  "conversationId": "conv-456",
  "type": "GROUP",
  "groupName": "Dev Team",
  "description": "Backend development team",
  "participantIds": ["user-123", "user-456", "user-789", "user-101"],
  "creatorId": "user-123",
  "avatarUrl": "https://...",
  "unreadCount": 0,
  "createdAt": "2024-06-16T10:55:00Z"
}
```

---

### List Conversations

Retrieves all conversations for the current user.

**Endpoint:**
```
GET /api/v1/communication/conversations?page=0&size=20&sortBy=RECENT
```

**Query Parameters:**
- `page` (optional) - Page number, default 0
- `size` (optional) - Results per page, default 20
- `sortBy` (optional) - `RECENT` or `NAME`, default RECENT

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "conversationId": "conv-123",
      "type": "DIRECT",
      "displayName": "John Doe",
      "avatarUrl": "https://...",
      "lastMessage": {
        "messageId": "msg-789",
        "content": "See you tomorrow!",
        "sentAt": "2024-06-16T10:50:00Z"
      },
      "unreadCount": 0,
      "updatedAt": "2024-06-16T10:50:00Z"
    }
  ],
  "totalElements": 8,
  "page": 0,
  "size": 20,
  "totalPages": 1
}
```

---

### Get Conversation Details

Retrieves information about a specific conversation.

**Endpoint:**
```
GET /api/v1/communication/conversations/{conversationId}
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "conversationId": "conv-123",
  "type": "DIRECT",
  "participantIds": ["user-123", "user-456"],
  "displayName": "John Doe",
  "description": null,
  "avatarUrl": "https://...",
  "createdAt": "2024-06-01T10:00:00Z",
  "updatedAt": "2024-06-16T10:50:00Z",
  "unreadCount": 0
}
```

---

### Leave Group Conversation

Removes you from a group conversation.

**Endpoint:**
```
DELETE /api/v1/communication/conversations/{conversationId}
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `204 No Content`

---

### Update Group Conversation

Updates group name or description.

**Endpoint:**
```
PUT /api/v1/communication/conversations/{conversationId}
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "groupName": "Dev Team (Updated)",
  "description": "Backend and frontend development team"
}
```

**Response:** `200 OK`
```json
{
  "conversationId": "conv-456",
  "type": "GROUP",
  "groupName": "Dev Team (Updated)",
  "description": "Backend and frontend development team",
  "updatedAt": "2024-06-16T11:00:00Z"
}
```

---

## Messages

### Send Message

Sends a message to a conversation.

**Endpoint:**
```
POST /api/v1/communication/conversations/{conversationId}/messages
```

**Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "content": "Hello, how are you?"
}
```

**Response:** `201 Created`
```json
{
  "messageId": "msg-123",
  "conversationId": "conv-456",
  "senderId": "user-123",
  "senderUsername": "john_doe",
  "content": "Hello, how are you?",
  "status": "SENT",
  "sentAt": "2024-06-16T11:05:00Z",
  "editedAt": null,
  "deliveryStatus": {
    "user-456": "DELIVERED"
  }
}
```

**Errors:**
- `400 Bad Request` - Empty message
- `403 Forbidden` - You are blocked by conversation participant
- `404 Not Found` - Conversation not found

---

### Get Messages

Retrieves messages from a conversation with pagination.

**Endpoint:**
```
GET /api/v1/communication/conversations/{conversationId}/messages?page=0&size=50&sortBy=DESC
```

**Query Parameters:**
- `page` (optional) - Page number, default 0
- `size` (optional) - Results per page, default 50
- `sortBy` (optional) - `ASC` (oldest first) or `DESC` (newest first), default DESC

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "messageId": "msg-789",
      "conversationId": "conv-456",
      "senderId": "user-456",
      "senderUsername": "jane_doe",
      "content": "That sounds great!",
      "status": "DELIVERED",
      "sentAt": "2024-06-16T11:10:00Z",
      "editedAt": null,
      "deliveryStatus": {
        "user-123": "READ",
        "user-456": "SENT"
      }
    },
    {
      "messageId": "msg-123",
      "conversationId": "conv-456",
      "senderId": "user-123",
      "senderUsername": "john_doe",
      "content": "Want to grab coffee?",
      "status": "SENT",
      "sentAt": "2024-06-16T11:05:00Z",
      "editedAt": null,
      "deliveryStatus": {
        "user-456": "READ"
      }
    }
  ],
  "totalElements": 45,
  "page": 0,
  "size": 50,
  "totalPages": 1
}
```

---

### Edit Message

Updates the content of a message you sent.

**Endpoint:**
```
PUT /api/v1/communication/conversations/{conversationId}/messages/{messageId}
```

**Headers:**
```
Authorization: Bearer <access_token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "content": "Actually, let's grab coffee tomorrow!"
}
```

**Response:** `200 OK`
```json
{
  "messageId": "msg-123",
  "conversationId": "conv-456",
  "senderId": "user-123",
  "senderUsername": "john_doe",
  "content": "Actually, let's grab coffee tomorrow!",
  "status": "SENT",
  "sentAt": "2024-06-16T11:05:00Z",
  "editedAt": "2024-06-16T11:08:00Z",
  "deliveryStatus": {
    "user-456": "READ"
  }
}
```

**Errors:**
- `403 Forbidden` - Can only edit your own messages
- `404 Not Found` - Message not found

---

### Delete Message

Removes a message from the conversation.

**Endpoint:**
```
DELETE /api/v1/communication/conversations/{conversationId}/messages/{messageId}
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `204 No Content`

**Notes:**
- Message is soft-deleted (remains in history but content is hidden)
- Only the sender can delete

---

### Mark Messages as Read

Updates delivery status for messages to "READ".

**Endpoint:**
```
POST /api/v1/communication/conversations/{conversationId}/messages/read
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "messageIds": ["msg-123", "msg-456", "msg-789"]
}
```

**Response:** `200 OK`
```json
{
  "markedAsRead": 3
}
```

---

## Attachments

### Upload an Attachment

Uploads a file and creates a temporary, owner-bound pending attachment.

**Endpoint:**
```
POST /api/v1/communication/attachments
```

**Headers:**
```
Authorization: Bearer <access_token>
Content-Type: multipart/form-data
```

**Multipart field:** `file`

**Response:** `200 OK`

```json
{
  "id": "server-issued-32-character-id",
  "type": "FILE",
  "mediaType": "text/plain",
  "url": "/api/v1/communication/attachments/files/<server-generated-name>",
  "fileName": "notes.txt",
  "fileSize": 128
}
```

The returned `id` is issued by the server and is bound to the authenticated uploader. Keep this identifier unchanged when submitting the attachment with a message. Do not generate a replacement identifier or treat the other response metadata as client-authoritative.

Pending uploads expire after the configured `app.storage.orphan-retention` period (default `PT24H`). The retention value also controls the orphan-file cleanup age.

### Send a Message with Uploaded Attachments

Upload each file first, then submit the returned attachment identifier in the message request:

```json
{
  "content": "Please review this file.",
  "clientMessageId": "client-generated-idempotency-key",
  "attachments": [
    {
      "id": "server-issued-32-character-id"
    }
  ]
}
```

The backend locks and validates every pending attachment in the message transaction. Each identifier must exist, be unexpired, belong to the authenticated sender, and occur only once in the request. Attachment type, URL, MIME type, file name, and size are loaded from the server-side pending record; values supplied for those fields by the client are not authoritative.

The pending record is consumed in the same database transaction that persists the message and its attachment rows. If message persistence rolls back, the pending claim rolls back as well. An attachment already consumed by a message cannot be attached again by reusing its identifier.

### Download an Attached File

**Endpoint:**
```
GET /api/v1/communication/attachments/files/{fileName}
```

The caller must be authenticated and must have active membership in the conversation containing the message that owns the attachment. A pending upload is not downloadable through this message-owned endpoint until it has been attached to a persisted message.

### Lifecycle and cleanup

- Pending upload metadata is stored in `pending_attachments`.
- Message-owned attachment metadata is stored in `message_attachments`.
- The scheduled cleanup retains files referenced by either a persisted message or an unexpired pending upload.
- Expired unreferenced files are eligible for deletion only after the configured retention window.
- Cleanup only considers backend-generated UUID-prefixed storage names and does not follow symbolic links.

Existing message attachments cannot be forwarded by inventing a new attachment ID. A forwarding/copy workflow must explicitly authorize and create a new pending upload before the destination message is submitted.

---

## Message Status

### Get Message Delivery Status

Retrieves detailed delivery status for a message.

**Endpoint:**
```
GET /api/v1/communication/conversations/{conversationId}/messages/{messageId}/delivery
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "messageId": "msg-123",
  "deliveryStatus": {
    "user-456": {
      "status": "READ",
      "deliveredAt": "2024-06-16T11:06:00Z",
      "readAt": "2024-06-16T11:07:00Z"
    },
    "user-789": {
      "status": "DELIVERED",
      "deliveredAt": "2024-06-16T11:05:30Z",
      "readAt": null
    }
  }
}
```

---

## Presence

### Update Presence Status

Sets your current presence status.

**Endpoint:**
```
PUT /api/v1/communication/presence
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "status": "ONLINE",
  "lastSeenAt": "2024-06-16T11:15:00Z"
}
```

**Response:** `200 OK`
```json
{
  "userId": "user-123",
  "status": "ONLINE",
  "lastSeenAt": "2024-06-16T11:15:00Z",
  "updatedAt": "2024-06-16T11:15:00Z"
}
```

**Status Values:**
- `ONLINE` - Currently active
- `AWAY` - Inactive but app running
- `OFFLINE` - Not using app

---

### Get User Presence

Retrieves presence status for a specific user.

**Endpoint:**
```
GET /api/v1/communication/presence/{userId}
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Response:** `200 OK`
```json
{
  "userId": "user-456",
  "status": "ONLINE",
  "lastSeenAt": "2024-06-16T11:15:00Z"
}
```

---

### Get Multiple Presences

Retrieves presence status for multiple users.

**Endpoint:**
```
POST /api/v1/communication/presence/batch
```

**Headers:**
```
Authorization: Bearer <access_token>
```

**Request Body:**
```json
{
  "userIds": ["user-456", "user-789", "user-101"]
}
```

**Response:** `200 OK`
```json
{
  "presences": [
    {
      "userId": "user-456",
      "status": "ONLINE",
      "lastSeenAt": "2024-06-16T11:15:00Z"
    },
    {
      "userId": "user-789",
      "status": "AWAY",
      "lastSeenAt": "2024-06-16T10:45:00Z"
    },
    {
      "userId": "user-101",
      "status": "OFFLINE",
      "lastSeenAt": "2024-06-16T08:30:00Z"
    }
  ]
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
| `403` | Forbidden (no permission) |
| `404` | Resource not found |
| `500` | Server error |

---

## Message Status Values

| Status | Meaning |
|--------|---------|
| `SENT` | Message delivered to server |
| `DELIVERED` | Delivered to recipient's device |
| `READ` | Recipient has read the message |
| `FAILED` | Delivery failed |

---

## Implementation Notes

- All timestamps are in ISO 8601 format with UTC timezone
- Soft deletion allows maintaining message history
- Presence status updates automatically when user goes offline
- Blocked users cannot send messages to you
- Message content is immutable; edits create new version
- Pagination uses 0-based indexing
- Unread count resets when user opens conversation

---

## Testing

**Using curl:**

```bash
# Create conversation
curl -X POST http://localhost:8081/api/v1/communication/conversations \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"participantId":"user-456","type":"DIRECT"}'

# Send message
curl -X POST http://localhost:8081/api/v1/communication/conversations/conv-123/messages \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"content":"Hello!"}'

# Get messages
curl -X GET 'http://localhost:8081/api/v1/communication/conversations/conv-123/messages' \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"

# Update presence
curl -X PUT http://localhost:8081/api/v1/communication/presence \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status":"ONLINE"}'
```

---

## See Also

- [Identity API](identity-api.md) — User profiles and sessions
- [Social API](social-api.md) — Friends and blocking
- [API Overview](../api/) — All available endpoints
