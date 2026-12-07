# Bounded Contexts - Detailed Guide

In-depth documentation of each domain boundary in the Chat App.

---

## Overview

The Chat App is organized into three independent bounded contexts, each responsible for a specific domain. This document provides detailed information about the responsibilities, entities, services, and design decisions of each context.

**Contexts:**
1. **Identity Context** — User accounts and authentication
2. **Social Context** — Relationships and discovery
3. **Communication Context** — Messaging and presence

---

## 1. Identity Context

### Purpose

Manages the user lifecycle, authentication, and authorization. Provides the single source of truth for user identity and sessions.

### Responsibilities

- User registration with email/password
- User login and authentication
- JWT token generation and validation
- Email verification for account security
- Password reset workflow
- User profile management
- Session tracking and management
- Account security features

### Domain Entities

#### User
```java
public class User {
  String userId;           // Unique identifier
  String email;            // Unique, required
  String username;         // Unique, required
  String displayName;      // User's display name
  String bio;              // User bio/description
  String avatarUrl;        // Profile picture URL
  String passwordHash;     // Hashed password (never exposed)
  boolean emailVerified;   // Email verification status
  Instant createdAt;       // Account creation time
  Instant updatedAt;       // Last update time
  Instant lastLoginAt;     // Last login timestamp
}
```

#### UserSession
```java
public class UserSession {
  String sessionId;        // Unique session identifier
  String userId;           // Reference to user
  String refreshToken;     // Stored refresh token
  String deviceInfo;       // Device/browser info
  String ipAddress;        // IP address for security
  Instant createdAt;       // Session start time
  Instant lastActivityAt;  // Last activity timestamp
  boolean isActive;        // Session status
}
```

#### VerificationToken
```java
public class VerificationToken {
  String tokenId;
  String userId;
  String email;
  String code;             // 6-digit verification code
  TokenType type;          // EMAIL_VERIFICATION, PASSWORD_RESET
  Instant createdAt;
  Instant expiresAt;
  boolean isUsed;
}
```

### Key Services

#### UserAccountApplicationService
- `register(email, password, username)` — Create new account
- `login(email, password)` — Authenticate user
- `refreshToken(refreshToken)` — Issue new tokens
- `verifyEmail(email, code)` — Confirm email ownership
- `requestPasswordReset(email)` — Initiate password reset
- `resetPassword(token, newPassword)` — Complete password reset
- `updateProfile(userId, displayName, bio, avatar)` — Update user info
- `getUser(userId)` — Retrieve user details
- `searchUsers(query, page)` — Find users

#### JwtTokenProvider
- `generateAccessToken(user)` — Create access token
- `generateRefreshToken(user)` — Create refresh token
- `validateToken(token)` — Verify token validity
- `extractUserId(token)` — Get user from token
- `revokeToken(token)` — Blacklist token

#### SessionManagementService
- `createSession(userId, deviceInfo, ipAddress)` — Start session
- `getActiveSessions(userId)` — List active sessions
- `logoutSession(sessionId)` — End single session
- `logoutAllSessions(userId)` — End all sessions
- `updateLastActivity(sessionId)` — Track activity

#### PasswordHasher
- `hash(password)` — Hash password with salt
- `verify(password, hash)` — Verify password

#### EmailSender
- `sendVerificationEmail(email, code)` — Send verification
- `sendPasswordResetEmail(email, token)` — Send reset link
- `sendWelcomeEmail(email)` — Welcome new user

### Database Schema (PostgreSQL)

```sql
-- Users table
CREATE TABLE users (
  user_id UUID PRIMARY KEY,
  email VARCHAR(255) UNIQUE NOT NULL,
  username VARCHAR(50) UNIQUE NOT NULL,
  display_name VARCHAR(255),
  bio TEXT,
  avatar_url VARCHAR(1000),
  password_hash VARCHAR(255) NOT NULL,
  email_verified BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP,
  updated_at TIMESTAMP,
  last_login_at TIMESTAMP
);

-- User sessions
CREATE TABLE user_sessions (
  session_id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES users(user_id),
  refresh_token VARCHAR(1000),
  device_info VARCHAR(500),
  ip_address VARCHAR(50),
  created_at TIMESTAMP,
  last_activity_at TIMESTAMP,
  is_active BOOLEAN
);

-- Verification tokens
CREATE TABLE verification_tokens (
  token_id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES users(user_id),
  email VARCHAR(255),
  code VARCHAR(10),
  type VARCHAR(50),  -- EMAIL_VERIFICATION, PASSWORD_RESET
  created_at TIMESTAMP,
  expires_at TIMESTAMP,
  is_used BOOLEAN
);
```

### Redis Usage

```
sessions:{sessionId} → session data (1 hour TTL)
token_blacklist:{token} → true (until expiry)
user:{userId} → cached user profile (30 minutes)
```

### API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/v1/auth/register` | Register new user |
| POST | `/api/v1/auth/login` | Login user |
| POST | `/api/v1/auth/refresh` | Refresh tokens |
| POST | `/api/v1/auth/verify-email` | Verify email |
| POST | `/api/v1/auth/resend-verification` | Resend verification |
| POST | `/api/v1/auth/password-reset` | Request reset |
| POST | `/api/v1/auth/password-reset/confirm` | Complete reset |
| GET | `/api/v1/auth/sessions` | List sessions |
| POST | `/api/v1/auth/sessions/{id}/logout` | Logout session |
| POST | `/api/v1/auth/logout-all` | Logout all sessions |
| GET | `/api/v1/users/me` | Get current user |
| GET | `/api/v1/users/{id}` | Get user profile |
| PUT | `/api/v1/users/me` | Update profile |

### Security Considerations

- Passwords never stored in plaintext; always hashed
- Email verification required for certain operations
- Session tokens have limited lifespan (1 hour)
- Refresh tokens have longer lifespan (7 days)
- IP address tracked for anomaly detection
- Login attempts can be rate-limited
- Old sessions can be revoked by user

---

## 2. Social Context

### Purpose

Manages user relationships and discovery. Enables users to find, connect with, and control interactions with other users.

### Responsibilities

- User search and discovery
- Friend request workflow
- Friend relationship management
- Blocking relationships
- Muting relationships
- Mutual friend discovery

### Domain Entities

#### FriendRequest
```java
public class FriendRequest {
  String requestId;        // Unique identifier
  String senderId;         // User sending request
  String recipientId;      // User receiving request
  FriendRequestStatus status; // PENDING, ACCEPTED, REJECTED
  Instant createdAt;
  Instant respondedAt;     // When request was answered
}
```

#### Friendship
```java
public class Friendship {
  String friendshipId;
  String userId1;          // First user
  String userId2;          // Second user
  Instant becameFriendsAt; // When friendship started
  boolean active;          // Can be soft-deleted
}
```

#### BlockRelationship
```java
public class BlockRelationship {
  String blockId;
  String blockerId;        // User doing blocking
  String targetUserId;     // User being blocked
  String blockReason;      // Optional reason
  Instant blockedAt;
}
```

#### MuteRelationship
```java
public class MuteRelationship {
  String muteId;
  String muterId;          // User doing muting
  String targetUserId;     // User being muted
  Instant mutedAt;
}
```

### Key Services

#### UserSearchService
- `searchUsers(query, page, size)` — Find users by name/email
- `getUserProfile(userId)` — Get public user profile
- `getMultipleProfiles(userIds)` — Batch profile fetch

**Search Implementation:**
- Uses Elasticsearch for fast full-text search
- Indexes user display names and usernames
- Results paginated (default 20 per page)
- Results enriched with relationship status

#### FriendRequestApplicationService
- `sendFriendRequest(senderId, recipientId)` — Create request
- `acceptFriendRequest(requestId)` — Accept request
- `rejectFriendRequest(requestId)` — Reject request
- `cancelFriendRequest(requestId)` — Cancel sent request
- `getPendingRequests(userId, page)` — List received requests

#### FriendshipService
- `getFriends(userId, page)` — List all friends
- `isFriend(userId1, userId2)` — Check friendship
- `removeFriend(friendshipId)` — Unfriend
- `getMutualFriends(userId1, userId2)` — Find common friends
- `getSuggestions(userId)` — Friend recommendations

#### BlockingService
- `blockUser(blockerId, targetId)` — Block user
- `unblockUser(blockId)` — Remove block
- `isBlocked(userId1, userId2)` — Check block status
- `getBlockedUsers(userId, page)` — List blocked users

#### MutingService
- `muteUser(muterId, targetId)` — Mute user
- `unmuteUser(muteId)` — Remove mute
- `isMuted(userId1, userId2)` — Check mute status
- `getMutedUsers(userId, page)` — List muted users

### Database Schema (PostgreSQL)

```sql
-- Friend requests
CREATE TABLE friend_requests (
  request_id UUID PRIMARY KEY,
  sender_id UUID NOT NULL,
  recipient_id UUID NOT NULL,
  status VARCHAR(50),  -- PENDING, ACCEPTED, REJECTED
  created_at TIMESTAMP,
  responded_at TIMESTAMP,
  FOREIGN KEY (sender_id) REFERENCES users(user_id),
  FOREIGN KEY (recipient_id) REFERENCES users(user_id),
  UNIQUE(sender_id, recipient_id)
);

-- Friendships (symmetric relationship)
CREATE TABLE friendships (
  friendship_id UUID PRIMARY KEY,
  user_id_1 UUID NOT NULL,
  user_id_2 UUID NOT NULL,
  became_friends_at TIMESTAMP,
  active BOOLEAN DEFAULT TRUE,
  FOREIGN KEY (user_id_1) REFERENCES users(user_id),
  FOREIGN KEY (user_id_2) REFERENCES users(user_id),
  UNIQUE(LEAST(user_id_1, user_id_2), GREATEST(user_id_1, user_id_2))
);

-- Blocking relationships (asymmetric)
CREATE TABLE block_relationships (
  block_id UUID PRIMARY KEY,
  blocker_id UUID NOT NULL,
  target_user_id UUID NOT NULL,
  block_reason VARCHAR(500),
  blocked_at TIMESTAMP,
  FOREIGN KEY (blocker_id) REFERENCES users(user_id),
  FOREIGN KEY (target_user_id) REFERENCES users(user_id),
  UNIQUE(blocker_id, target_user_id)
);

-- Muting relationships (asymmetric)
CREATE TABLE mute_relationships (
  mute_id UUID PRIMARY KEY,
  muter_id UUID NOT NULL,
  target_user_id UUID NOT NULL,
  muted_at TIMESTAMP,
  FOREIGN KEY (muter_id) REFERENCES users(user_id),
  FOREIGN KEY (target_user_id) REFERENCES users(user_id),
  UNIQUE(muter_id, target_user_id)
);
```

### Elasticsearch Configuration

```
Index: users
Settings:
  shards: 5
  replicas: 1
Mapping:
  username (text, analyzed)
  display_name (text, analyzed)
  email (keyword)
  user_id (keyword)
```

### API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/v1/social/search` | Search users |
| POST | `/api/v1/social/friend-requests` | Send request |
| GET | `/api/v1/social/friend-requests` | Get pending requests |
| POST | `/api/v1/social/friend-requests/{id}/accept` | Accept request |
| POST | `/api/v1/social/friend-requests/{id}/reject` | Reject request |
| DELETE | `/api/v1/social/friend-requests/{id}` | Cancel request |
| GET | `/api/v1/social/friends` | List friends |
| DELETE | `/api/v1/social/friends/{id}` | Remove friend |
| GET | `/api/v1/social/friends/{id}/mutual` | Mutual friends |
| POST | `/api/v1/social/blocks` | Block user |
| DELETE | `/api/v1/social/blocks/{id}` | Unblock |
| GET | `/api/v1/social/blocks` | List blocked |
| POST | `/api/v1/social/mutes` | Mute user |
| DELETE | `/api/v1/social/mutes/{id}` | Unmute |
| GET | `/api/v1/social/mutes` | List muted |

### Blocking & Muting Enforcement

**Blocked Users Cannot:**
- Message you
- See your profile
- See your friends list
- Find you in search (blocked user perspective)

**Muted Users Can:**
- Still interact with you
- You receive messages silently
- No notifications generated

---

## 3. Communication Context

### Purpose

Manages real-time and asynchronous messaging between users. Provides conversations, messaging, and presence tracking.

### Sub-domains

#### 3a. Conversation Management

Represents the container for messages between users.

##### Entities

```java
public class Conversation {
  String conversationId;
  ConversationType type;   // DIRECT, GROUP
  Set<String> participantIds; // Users in conversation
  String groupName;        // Only for GROUP
  String groupDescription; // Only for GROUP
  String groupAvatarUrl;   // Only for GROUP
  String creatorId;        // Who created group
  Instant createdAt;
  Instant updatedAt;
}
```

##### Services

- `createDirectConversation(user1, user2)` — Create 1-on-1
- `createGroupConversation(creatorId, members, name)` — Create group
- `getConversations(userId, page)` — List user's conversations
- `getConversationDetails(conversationId)` — Get conversation info
- `addMembersToGroup(conversationId, memberIds)` — Add to group
- `removeFromGroup(conversationId, userId)` — Leave group
- `updateGroupInfo(conversationId, name, description)` — Modify group

#### 3b. Messaging

Handles message creation, retrieval, editing, and deletion.

##### Entities

```java
public class Message {
  String messageId;
  String conversationId;   // Parent conversation
  String senderId;         // Message author
  String content;          // Message text
  MessageStatus status;    // SENT, DELIVERED, etc
  Instant sentAt;
  Instant editedAt;        // null if not edited
  Instant deletedAt;       // null if not deleted
  Map<String, DeliveryStatus> deliveryStatus; // Per-recipient
}
```

##### Services

- `sendMessage(conversationId, senderId, content)` — Send message
- `getMessages(conversationId, page)` — Retrieve paginated
- `editMessage(messageId, newContent)` — Edit message
- `deleteMessage(messageId)` — Delete message
- `markAsRead(messageIds)` — Update delivery status
- `getDeliveryStatus(messageId)` — Check who read

##### Message Delivery Flow

```
1. sendMessage() → Message created with status SENT
2. Publish event to RabbitMQ
3. Delivery service consumes event
4. Message marked DELIVERED to recipient's device
5. When recipient opens app, updates to READ
6. Delivery service publishes READ event
7. Sender sees message as READ
```

#### 3c. Presence

Tracks user online/away/offline status.

##### Entities

```java
public class PresenceStatus {
  String userId;
  Status status;           // ONLINE, AWAY, OFFLINE
  Instant lastSeenAt;      // Last time user was active
  Instant updatedAt;
  String deviceInfo;       // Optional device info
}
```

**Status Meanings:**
- `ONLINE` — User actively using app
- `AWAY` — App open but inactive (e.g., locked phone)
- `OFFLINE` — App closed, user not using

##### Services

- `updatePresence(userId, status)` — Update user status
- `getPresence(userId)` — Get current status
- `getPresences(userIds)` — Batch get status
- `autoOffline(userId, delayMinutes)` — Auto-mark offline

### Database Schema (PostgreSQL)

```sql
-- Conversations
CREATE TABLE conversations (
  conversation_id UUID PRIMARY KEY,
  type VARCHAR(50),  -- DIRECT, GROUP
  group_name VARCHAR(255),  -- null for DIRECT
  group_description TEXT,
  group_avatar_url VARCHAR(1000),
  creator_id UUID,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);

-- Conversation participants
CREATE TABLE conversation_participants (
  participant_id UUID PRIMARY KEY,
  conversation_id UUID NOT NULL,
  user_id UUID NOT NULL,
  joined_at TIMESTAMP,
  last_read_at TIMESTAMP,
  unread_count INT,
  FOREIGN KEY (conversation_id) REFERENCES conversations(conversation_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  UNIQUE(conversation_id, user_id)
);

-- Messages
CREATE TABLE messages (
  message_id UUID PRIMARY KEY,
  conversation_id UUID NOT NULL,
  sender_id UUID NOT NULL,
  content TEXT NOT NULL,
  status VARCHAR(50),  -- SENT, DELIVERED, READ
  sent_at TIMESTAMP,
  edited_at TIMESTAMP,
  deleted_at TIMESTAMP,
  FOREIGN KEY (conversation_id) REFERENCES conversations(conversation_id),
  FOREIGN KEY (sender_id) REFERENCES users(user_id)
);

-- Message delivery status per recipient
CREATE TABLE message_delivery_status (
  delivery_id UUID PRIMARY KEY,
  message_id UUID NOT NULL,
  recipient_id UUID NOT NULL,
  status VARCHAR(50),  -- SENT, DELIVERED, READ
  delivered_at TIMESTAMP,
  read_at TIMESTAMP,
  FOREIGN KEY (message_id) REFERENCES messages(message_id),
  FOREIGN KEY (recipient_id) REFERENCES users(user_id),
  UNIQUE(message_id, recipient_id)
);

-- User presence
CREATE TABLE presence_statuses (
  user_id UUID PRIMARY KEY,
  status VARCHAR(50),  -- ONLINE, AWAY, OFFLINE
  last_seen_at TIMESTAMP,
  updated_at TIMESTAMP,
  device_info VARCHAR(500),
  FOREIGN KEY (user_id) REFERENCES users(user_id)
);
```

### API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/v1/communication/conversations` | Create direct |
| POST | `/api/v1/communication/conversations/groups` | Create group |
| GET | `/api/v1/communication/conversations` | List conversations |
| GET | `/api/v1/communication/conversations/{id}` | Get details |
| DELETE | `/api/v1/communication/conversations/{id}` | Leave/delete |
| PUT | `/api/v1/communication/conversations/{id}` | Update group |
| POST | `/api/v1/communication/conversations/{id}/messages` | Send message |
| GET | `/api/v1/communication/conversations/{id}/messages` | Get messages |
| PUT | `/api/v1/communication/conversations/{id}/messages/{mid}` | Edit message |
| DELETE | `/api/v1/communication/conversations/{id}/messages/{mid}` | Delete message |
| POST | `/api/v1/communication/conversations/{id}/messages/read` | Mark read |
| PUT | `/api/v1/communication/presence` | Update presence |
| GET | `/api/v1/communication/presence/{id}` | Get presence |
| POST | `/api/v1/communication/presence/batch` | Batch presence |

### Integration with Social Context

The Communication context respects Social context decisions:

```
Before sending message:
  1. Check if sender is blocked by recipient
     → If yes, return 403 Forbidden
  2. Check if recipient is blocked by sender
     → Message goes through (sender's choice)
  3. Check if recipient muted sender
     → Message goes through (no notifications)
```

---

## Cross-Context Boundaries

### Identity ↔ Social
- Social requires authenticated user from Identity
- Social queries user profiles from Identity
- Events: user registered, user deleted

### Identity ↔ Communication
- Communication requires authenticated user from Identity
- Events: user registered, user deleted

### Social ↔ Communication
- Communication checks blocking status before allowing messages
- Communication checks muting status for notifications
- Events: user blocked, user muted

---

## Event-Driven Communication

Contexts communicate asynchronously via events published to RabbitMQ:

**Identity Events:**
- `UserRegistered` — New user account
- `UserDeleted` — Account deleted
- `EmailVerified` — Email confirmed

**Social Events:**
- `FriendRequestSent` — New friend request
- `FriendshipCreated` — Users became friends
- `UserBlocked` — User blocked another
- `UserMuted` — User muted another

**Communication Events:**
- `MessageSent` — New message created
- `MessageDelivered` — Message delivered to device
- `MessageRead` — Message was read
- `PresenceChanged` — User status changed

---

## Consistency Guarantees

| Context | Guarantee | Implementation |
|---------|-----------|-----------------|
| Identity | Strong | Database transactions, immediate updates |
| Social | Strong | Database transactions, immediate updates |
| Communication | Eventual | RabbitMQ for async delivery, retries |

---

## See Also

- [Architecture Overview](overview.md) — System-wide architecture
- [Project Structure](project-structure.md) — Code organization by context
- [API Documentation](../api/) — REST endpoints for each context
