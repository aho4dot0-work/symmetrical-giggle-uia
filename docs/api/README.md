# API Documentation Index

Maintained REST API reference for the Chat Application, organized by business capability.

> API documentation is a maintained reference, not an executable contract. Verify endpoint mappings, authentication rules, request/response DTOs, validation, and status codes against the current backend source, tests, and generated OpenAPI specification before relying on an entry.

## API domains

| Domain | Base path | Responsibility |
|---|---|---|
| Identity | \`/api/v1/auth/\`, \`/api/v1/users/\` | Authentication, user accounts, profiles and sessions |
| Social | \`/api/v1/social/\` | User discovery, relationships and social controls |
| Communication | \`/api/v1/communication/\` | Conversations, messages, attachments and presence |

## Base URL

Local development default: \`http://localhost:8081\`.

## Authentication

Most API resources require a JWT access token:

\`\`\`http
Authorization: Bearer <access-token>
\`\`\`

The current \`SecurityConfig\` explicitly permits a set of authentication and account-verification routes, public avatar/wallpaper resources, actuator endpoints, and API documentation endpoints. Do not infer that every route under an authentication-related controller is public. The security matcher is the source of truth for the current filter-chain rules.

Tokens are issued through the authentication flows documented in [Identity API](identity-api.md). Token refresh and verification routes must be checked against the current security configuration before being called without an access token.

## API references

- [Identity API](identity-api.md) — registration, authentication, verification, profiles and sessions.
- [Social API](social-api.md) — search, friend requests, friendships, blocking and muting.
- [Communication API](communication-api.md) — conversations, messages, attachments, reactions and presence.

## Interactive API documentation

When the backend is running:

- Swagger UI: \`http://localhost:8081/swagger-ui/index.html\`
- OpenAPI JSON: \`http://localhost:8081/v3/api-docs\`

The generated OpenAPI document is the preferred machine-readable API snapshot for the running build. It must still be reviewed alongside authorization rules and behavior tests.

## Message synchronization

The current Android client uses the REST message synchronization endpoint under the conversation message resource. The three-second polling loop remains in the checked-in Android source. WebSocket delivery is an accepted target but is not implemented end-to-end. See [Real-time Messaging](../architecture/realtime-messaging.md).

## Related documentation

- [Architecture Overview](../architecture/overview.md)
- [Current Implementation Baseline](../architecture/current-state.md)
- [Testing Guide](../development/testing.md)
