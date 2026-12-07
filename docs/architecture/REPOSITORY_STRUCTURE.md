# Repository Structure

The repository is organized by deployable application/platform:

- `backend/`: Spring Boot backend and its database/infrastructure resources.
- `android/`: Native Android application.
- `flutter/`: Reserved root for a future Flutter client.
- `docs/`: Architecture, API, development, and project documentation.
- `scripts/`: Repository-level helper scripts.

The Web frontend has been removed. Android is a first-class top-level client. Flutter is reserved as a separate top-level client directory.

## Real-time messaging target

The Android chat screen must receive new-message events over an authenticated WebSocket connection. REST remains responsible for message history, pagination, uploads, and other request/response operations. The WebSocket channel is the target for real-time message delivery and must authenticate connections and enforce conversation membership before delivering events. A reconnect must trigger a REST history reconciliation to avoid message gaps.

The current Android `ChatViewModel` still contains the legacy three-second REST synchronization loop. The WebSocket migration is not complete until the backend event contract, authenticated connection/subscription authorization, Android lifecycle-aware socket client, reconnect handling, and integration tests are implemented together.
