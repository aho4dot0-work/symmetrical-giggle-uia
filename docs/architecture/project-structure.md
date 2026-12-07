# Repository Structure

This repository contains only the backend and native Android application. The future Flutter client has a separate root-level placeholder so it can be introduced without nesting one client inside another.

```text
chat-app/
├── backend/       # Spring Boot API, domain modules, persistence, migrations
├── android/       # Native Android application
├── flutter/       # Reserved root for a future Flutter application
├── docs/          # Architecture, API, development and project documentation
├── scripts/       # Backend and infrastructure development scripts
├── README.md
├── GETTING_STARTED.md
└── LICENSE
```

## Platform responsibilities

- `backend/` owns business rules, persistence, REST endpoints, authentication, and real-time message delivery.
- `android/` is the native Android client. It consumes the backend API and real-time messaging channel.
- `flutter/` is reserved for a future independent Flutter client. It is not part of the Android module.
- `docs/` and `scripts/` are platform-neutral repository resources unless a subdirectory explicitly says otherwise.

## Runtime data and generated files

User-uploaded attachments, avatars, and wallpapers are runtime data. They must not be committed under `backend/uploads/`; use external object storage for production and local ignored storage for development. Build outputs, caches, logs, credentials, and machine-local configuration are excluded through the root `.gitignore`.

## Real-time messaging target

Android chat screens must receive new-message events over an authenticated WebSocket connection. REST remains responsible for message history, pagination, uploads, and request/response operations. The WebSocket channel must authenticate the connection, enforce conversation membership, deliver events only to authorized participants, and support reconnect/reconciliation to avoid message gaps.

The current Android `ChatViewModel` still contains the legacy three-second REST synchronization loop. The WebSocket migration is not complete until the backend event contract, authenticated connection/subscription authorization, Android lifecycle-aware socket client, reconnect handling, and integration tests are implemented together.
