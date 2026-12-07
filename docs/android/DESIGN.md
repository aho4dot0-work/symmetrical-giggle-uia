# ChatApp Android — Design Document

**Single Source of Truth (SSOT)** for the Android frontend: architecture, features, resources, XML design, navigation, backend mapping, UI state, and implementation roadmap.

**Last updated:** June 27, 2026  
**Language:** Java 11 · **Min SDK:** 24 · **Target SDK:** 36 · **Design system:** Material Design 3

---

## Table of Contents

1. [System Overview](#1-system-overview)
2. [Architecture](#2-architecture)
3. [Feature Modules](#3-feature-modules)
4. [Package Structure](#4-package-structure)
5. [Resource Organization](#5-resource-organization)
6. [Local Development & Testing](#6-local-development--testing)
7. [Navigation](#7-navigation)
8. [Activities](#8-activities)
8. [Fragments](#8-fragments)
9. [XML Layouts](#9-xml-layouts)
10. [Menus](#10-menus)
11. [Navigation Graphs](#11-navigation-graphs)
12. [Drawables](#12-drawables)
13. [Themes](#13-themes)
14. [Colors](#14-colors)
15. [Typography](#15-typography)
16. [Dimensions](#16-dimensions)
17. [Strings](#17-strings)
18. [RecyclerView Items](#18-recyclerview-items)
19. [Custom Views](#19-custom-views)
20. [Reusable Components](#20-reusable-components)
21. [Backend Mapping](#21-backend-mapping)
22. [API Mapping](#22-api-mapping)
23. [UI State](#23-ui-state)
24. [Design Rules](#24-design-rules)
25. [Naming Convention](#25-naming-convention)
26. [Implementation Roadmap](#26-implementation-roadmap)

**Appendices**

- [Appendix A: Development Environment](#appendix-a-development-environment)
- [Appendix B: Feature Quick Index](#appendix-b-feature-quick-index)
- [Appendix C: Existing vs Planned Resources](#appendix-c-existing-vs-planned-resources)

---

## 1. System Overview

### Purpose

ChatApp Android is a mobile client for a REST-based chat and social graph platform. Users authenticate, discover friends, manage conversations (direct and group), and exchange messages. Real-time delivery uses **REST polling** in the MVP; WebSocket is not implemented on the backend.

### Tech Stack

| Layer | Technology |
|-------|------------|
| UI | Material Design 3, ViewBinding (recommended), ConstraintLayout |
| Architecture | Clean Architecture + MVVM |
| DI | Dagger 2 |
| Async state | LiveData + ViewModel |
| Network | Retrofit 2, OkHttp, Gson |
| Local storage | Room, EncryptedSharedPreferences |
| Navigation | Jetpack Navigation Component |
| Auth | Local email/password + Firebase Google Sign-In |

### UI Architecture Summary

- **Minimize Activities, maximize Fragments** for authenticated flows.
- **Single authenticated shell:** `MainActivity` hosts bottom navigation and nested nav graphs.
- **Auth flow:** separate activity host (interim: Login/Register activities; target: `AuthActivity` + `nav_auth`).
- **Feature-first packages:** `authentication`, `relationship`, `conversation`, `messaging`, `core`, `shared`, `presentation`.

### Scope Boundaries

| In scope | Out of scope / deferred |
|----------|-------------------------|
| Login, register, Google Sign-In, token refresh | Profile edit API (read-only profile UI) |
| User search, friends, friend requests | Blocks/mutes list screens (no list API) |
| Block/mute actions from profile | WebSocket / live push |
| Conversations (direct, group, participants) | Typing indicators, push notifications |
| Messages (send, poll, edit, delete, receipts) | Home feed content (placeholder only) |
| Presence via polling | |

### Design Principles

1. **Material Design 3** — prefer official M3 components over custom widgets.
2. **Backend truth** — never invent screens or fields unsupported by the API.
3. **Mirror principle** — documentation follows Feature → Activity → Fragment → Layout → API.
4. **Single SSOT** — this document is the only Android design reference in `docs/android/`.

---

## 2. Architecture

### Clean Architecture Layers

```mermaid
flowchart TB
    subgraph presentation [Presentation]
        Activity[Activities]
        Fragment[Fragments]
        Adapter[Adapters]
    end
    subgraph application [Application]
        VM[ViewModels]
        UC[Use Cases]
    end
    subgraph domain [Domain]
        Entity[Entities]
        RepoIface[Repository Interfaces]
    end
    subgraph infrastructure [Infrastructure]
        RepoImpl[Repository Impl]
        Service[Retrofit Services]
        Room[Room DAOs]
        Mapper[Mappers]
    end
    Fragment --> VM
    VM --> UC
    UC --> RepoIface
    RepoImpl --> RepoIface
    RepoImpl --> Service
    RepoImpl --> Room
    Service --> Mapper
    Mapper --> Entity
```

**Dependency rule:** Presentation → Application → Domain ← Infrastructure.

### MVVM Data Flow

```
User action → Fragment → ViewModel → UseCase → Repository
Repository → Result/Entity → ViewModel → LiveData<State> → Fragment updates UI
```

### Dependency Injection

`ChatApplication` bootstraps `AppComponent` (Dagger 2):

| Module | Provides |
|--------|----------|
| `NetworkModule` | OkHttp, Retrofit, interceptors, services |
| `PersistenceModule` | Room `AppDatabase`, DAOs |
| `RepositoryModule` | `AuthRepository`, `SocialRepository` |

**Manifest requirement:** register `android:name=".ChatApplication"` on `<application>`.

### Networking

- **Base URL:** `BuildConfig.API_BASE_URL` sourced from Gradle build configuration.
- **Interceptors:** `AuthInterceptor` (Bearer token), `TokenRefreshInterceptor` (401 → refresh).
- **Errors:** map to `ApiError` → domain exceptions (`AuthenticationException`, `ValidationException`, `NetworkException`).

### Local Development & Testing

This section defines the development-only network strategy for Android testing and demos on emulator, USB, wireless debugging, and ngrok-based tunnels. It is intentionally separate from production architecture.

#### Why ngrok is used

- Android emulators and physical devices often cannot reach a local backend host with the same loopback address.
- `ngrok` provides a temporary HTTPS endpoint that mirrors the local backend without changing application code.
- It is used only for local development and demos, not for production hosting.

#### When to use it

- Use the emulator target for quick local verification when the backend runs on the same machine.
- Use a physical-device target (USB or wireless debugging) with the workstation's LAN IP when testing against a locally running backend.
- Use ngrok when demonstrating the app from a physical device without wiring the device to the local machine over the same network.

#### Backend startup

1. Start the backend locally from the backend module.
2. The backend listens on port `8081` by default.
3. Example command:
   - `./gradlew bootRun`

#### ngrok tunnel startup

1. Install `ngrok` and authenticate it.
2. Expose the backend port:
   - `ngrok http 8081`
3. Copy the generated HTTPS URL (for example `https://abc123.ngrok-free.app`).
4. Use that URL as the build-time API base URL for the Android app.

#### Android target switching

The Android app resolves its API base URL from a single build-time source:

- `BuildConfig.API_BASE_URL`
- Supplied by Gradle via one of the following:
  - `-PchatappApiBaseUrl=...`
  - `CHATAPP_API_BASE_URL=...` environment variable
  - default value in `android/gradle.properties`

Recommended values:

- Current Backend (ngrok): `https://***REMOVED_NGROK_ENDPOINT***/`
- Production: `https://<production-api-host>/`

The app never needs code changes to swap between these targets; only the build configuration changes.

#### Network security configuration

- Debug builds allow cleartext traffic for local development endpoints.
- Production builds keep the default secure transport behavior.
- For physical-device testing, use the workstation's LAN IP or ngrok HTTPS. Do not hardcode ngrok URLs in source code.

#### Troubleshooting

- If the app cannot reach the backend, confirm the backend is running and the configured URL in `gradle.properties` is correct (currently `https://***REMOVED_NGROK_ENDPOINT***/`).
- If a physical device cannot reach the backend, confirm the workstation IP is correct and that the device is on the same local network or use an ngrok HTTPS URL.
- If an HTTPS ngrok tunnel is used, ensure the URL includes the trailing slash and is passed as the Gradle property or environment variable.
- If the app still cannot connect, check the device logs for TLS or cleartext policy errors and verify the backend is listening on port `8081`.

### Local Storage

| Store | Purpose |
|-------|---------|
| EncryptedSharedPreferences | access/refresh tokens, expiry, user id |
| Room | users, friends, friend requests, blocks, mutes (cache) |
| Planned Room tables | conversations, participants, messages, drafts |

### Error Handling

Standard backend error body:

```json
{
  "timestamp": "...",
  "status": 400,
  "error": "BAD_REQUEST",
  "code": "VALIDATION_ERROR",
  "message": "Validation failed.",
  "path": "/api/v1/auth/login",
  "details": { "email": "must not be blank" }
}
```

UI surfaces `message` and field-level `details` via `TextInputLayout.setError()` or Snackbar.

---

## 3. Feature Modules

Each feature documents the full **mirror stack**: Activity → Fragment → Layout → Adapter → API.

---

### 3.1 Authentication (`authentication`)

| Layer | Component | Status |
|-------|-----------|--------|
| Activity | `SplashActivity` → §7 | Implemented |
| Activity | `LoginActivity` (interim) → §7 | Implemented |
| Activity | `RegisterActivity` (interim) → §7 | Implemented |
| Activity | `AuthActivity` (target) → §7 | Stub, not in manifest |
| Fragment | `LoginFragment` → §8 | Implemented |
| Fragment | `RegisterFragment` → §8 | Implemented |
| Fragment | `ForgotPasswordFragment` → §8 | Planned |
| Fragment | `ResetPasswordFragment` → §8 | Planned |
| Fragment | `VerifyEmailFragment` → §8 | Planned |
| Layout | `fragment_login.xml`, `fragment_register.xml` → §9 | **Missing** |
| ViewModel | `SplashViewModel`, `LoginViewModel`, `RegisterViewModel` → §23 | Implemented |
| Use cases | Login, Register, RefreshToken, Logout, GoogleSignIn | Implemented |
| Repository | `AuthRepository` / `AuthRepositoryImpl` | Implemented |
| Service | `AuthService` → §22 | Implemented |
| API | `/api/v1/auth/*` → §21 | Partial (core flows) |

**Auth flow:**

```mermaid
stateDiagram-v2
    [*] --> Splash
    Splash --> Main: SessionValid
    Splash --> Login: NoSession
    Login --> Main: Success
    Login --> Register: Navigate
    Register --> Login: Success
    Register --> Login: Back link
```

---

### 3.2 Social Graph (`relationship`)

| Layer | Component | Status |
|-------|-----------|--------|
| Activity | `MainActivity` (host) → §7 | Implemented |
| Fragment | `SearchUsersFragment` → §8 | Planned |
| Fragment | `FriendsListFragment` → §8 | Planned |
| Fragment | `FriendRequestsFragment` → §8 | Planned |
| Fragment | `UserProfileFragment` → §8 | Planned |
| Layout | `fragment_search_users.xml`, etc. → §9 | Planned |
| Adapter | `SearchResultsAdapter`, `FriendsListAdapter`, `FriendRequestsAdapter` → §18 | Planned |
| ViewModel | `SearchUsersViewModel`, `FriendsListViewModel`, `FriendRequestsViewModel` → §23 | Planned |
| Use cases | SearchUsers, SendFriendRequest, GetFriendRequests, Accept, Reject, GetFriends, RemoveFriend, BlockUser, MuteUser | Implemented |
| Repository | `SocialRepository` / `SocialRepositoryImpl` | Implemented |
| Service | `SocialService` → §22 | Implemented |
| Room | Friend, FriendRequest, BlockedUser, MutedUser entities + DAOs | Implemented |
| API | `/api/v1/social/*` → §21 | Implemented |

---

### 3.3 Conversations (`conversation`)

| Layer | Component | Status |
|-------|-----------|--------|
| Activity | `MainActivity` (host) → §7 | Implemented |
| Fragment | `ConversationListFragment` → §8 | Planned (layout exists) |
| Fragment | `ConversationDetailFragment` → §8 | Planned |
| Fragment | `CreateDirectConversationFragment` → §8 | Planned |
| Fragment | `CreateGroupConversationFragment` → §8 | Planned |
| Fragment | `ParticipantManagementFragment` → §8 | Planned |
| Layout | `fragment_conversation_list.xml` → §9 | **Exists** |
| Layout | `item_conversation.xml` → §9 | Exists as `item_conversation_chat.xml` (rename) |
| Adapter | `ConversationListAdapter`, `ParticipantAdapter` → §18 | Planned |
| ViewModel | `ConversationListViewModel`, `ConversationDetailViewModel`, `CreateConversationViewModel` → §23 | Planned |
| Repository | `ConversationRepository` → §21 | Planned |
| Service | `ConversationService` → §22 | Planned |
| API | `/api/v1/communication/conversations/*` → §21 | Backend ready |

---

### 3.4 Messaging (`messaging`)

| Layer | Component | Status |
|-------|-----------|--------|
| Activity | `MainActivity` (host) → §7 | Implemented |
| Fragment | `ChatFragment` → §8 | Planned |
| Layout | `fragment_chat.xml`, message items → §9 | Planned |
| Adapter | `MessageAdapter` → §18 | Planned |
| ViewModel | `ChatViewModel` → §23 | Planned |
| Repository | `MessageRepository` → §21 | Planned |
| Service | `MessageService` → §22 | Planned |
| API | `/api/v1/communication/conversations/{id}/messages/*` → §21 | Backend ready |
| Polling | Adaptive interval while `ChatFragment` resumed | Planned |

---

### 3.5 Presentation Shell (`presentation`)

| Layer | Component | Status |
|-------|-----------|--------|
| Activity | `MainActivity` (`com.app.chatapp.MainActivity`) → §7 | Implemented (canonical) |
| Activity | `presentation.activity.MainActivity` | **Deprecated stub** — remove |
| Fragment | `HomeFragment` → §8 | Planned (placeholder) |
| Fragment | `ProfileFragment`, `SessionsFragment`, `LinkedProvidersFragment` → §8 | Planned |
| Layout | `activity_main.xml` → §9 | **Exists** |

---

## 4. Package Structure

Mirrors ~90% of `android/app/src/main/java/com/app/chatapp/`:

```
com.app.chatapp
├── ChatApplication.java
├── MainActivity.java                    # Canonical main host (manifest)
├── core/
│   ├── di/          AppComponent, NetworkModule, PersistenceModule, RepositoryModule
│   ├── network/     AuthInterceptor, TokenRefreshInterceptor, ApiError, ApiUtils
│   ├── security/    TokenManager, TokenProvider
│   ├── exception/   DomainException, AuthenticationException, ValidationException, NetworkException
│   └── utils/       Result
├── shared/
│   ├── network/     PaginatedResponse
│   └── storage/     AppDatabase, entities, DAOs
├── authentication/
│   ├── domain/      User, AuthToken, AuthRepository
│   ├── application/ usecase/, viewmodel/
│   ├── infrastructure/ network/, repository/, mapper/
│   └── presentation/ fragment/
├── relationship/
│   ├── domain/      entities, SocialRepository
│   ├── application/ usecase/
│   ├── infrastructure/ network/, repository/, mapper/
│   └── presentation/ (planned) fragment/, adapter/
├── conversation/    (planned — full tree in Phase 3)
├── messaging/       (planned — Phase 4)
└── presentation/
    └── activity/    SplashActivity, LoginActivity, RegisterActivity, AuthActivity
```

---

## 5. Resource Organization

### Target `res/` Tree

```
res/
├── layout/                    # Activity shells only
│   ├── activity_main.xml
│   ├── activity_splash.xml
│   └── activity_auth.xml
├── layout-auth/               # Login, register, forgot, verify
├── layout-home/
├── layout-conversation/
├── layout-messaging/
├── layout-social/
├── layout-profile/
├── layout-common/             # Includes, state views, dialogs, bottom sheets
├── drawable/
├── drawable-auth/
├── drawable-chat/
├── drawable-social/
├── drawable-common/
├── menu/
├── navigation/
├── anim/
├── animator/
├── transition/
├── color/
├── values/
├── values-night/
├── values-land/
├── values-sw600dp/
├── xml/
└── mipmap/
```

**Why feature subfolders:** parallel implementation, clear ownership, easier code review.

**Note:** Android Gradle supports flat `res/layout/` with naming prefixes (`fragment_auth_login.xml`) if subfolders are not configured; prefer prefixed names in flat layout until `sourceSets` add feature folders.

---

## 6. Navigation

### Activity-Level Flow

```mermaid
flowchart TD
    Splash[SplashActivity] -->|session valid| Main[MainActivity]
    Splash -->|no session| Login[LoginActivity interim]
    Login --> Register[RegisterActivity]
    Login --> Main
    Register --> Login
    AuthTarget[AuthActivity target] -.->|replaces| Login
    Main --> Logout[Logout] --> Splash
```

### MainActivity Bottom Navigation

| Menu ID | Label | Graph | Start destination |
|---------|-------|-------|-------------------|
| `item_1` | Home | `nav_home` | `HomeFragment` |
| `item_2` | Chat | `nav_conversation` | `ConversationListFragment` |
| `item_3` | Search | `nav_social` | `SearchUsersFragment` |
| `item_4` | Friend | `nav_social` | `FriendsListFragment` |
| `item_5` | Profile | `nav_profile` | `ProfileFragment` |

**Wiring (required):** add `navigation-ui` dependency; `NavigationUI.setupWithNavController(bottomNav, navController)`.

**Bottom bar visibility:** hide on `ChatFragment`, `ConversationDetailFragment`, `CreateConversationFragment`, `UserProfileFragment`.

### Back Stack Rules

- Bottom-nav top-level destinations: save state, restore on reselect.
- Chat push: `ConversationListFragment` → `ChatFragment`; back pops to list.
- Auth activities: `finish()` after navigating to Main.
- Logout: clear back stack → `SplashActivity`.

### Deep Links (planned)

| URI | Destination |
|-----|-------------|
| `chatapp://conversation/{conversationId}` | `ChatFragment` |
| `chatapp://reset-password?token={token}` | `ResetPasswordFragment` |
| `chatapp://verify-email?token={token}` | `VerifyEmailFragment` |

### Auth Migration Path

| Current (interim) | Target |
|-------------------|--------|
| `LoginActivity` + `RegisterActivity` | Single `AuthActivity` + `nav_auth` |
| Activity `Intent` for register | Nav action `login → register` |
| Not in manifest: `AuthActivity` | Add to manifest; remove Login/Register activities |

### Known Fixes Required

| Issue | Resolution |
|-------|------------|
| `nav_graph.xml` startDestination = `nav_auth` | Change to `nav_conversation` or `nav_home` |
| `nav_messaging` id typo `nav_messaging.xml` | Rename id to `nav_messaging` |
| `chatListFragment` referenced but undefined | Add fragment to `nav_conversation` |
| Duplicate `MainActivity` | Keep `com.app.chatapp.MainActivity` only |

---

## 7. Activities

### SplashActivity

| Property | Value |
|----------|-------|
| **Purpose** | Launcher; session check; route to Main or Login |
| **Layout** | `activity_splash.xml` (planned) |
| **Fragments** | None |
| **ViewModel** | `SplashViewModel` |
| **Theme** | `Theme.ChatApp` |
| **Navigation** | SessionValid → `MainActivity`; NoSession → `LoginActivity` |
| **Lifecycle** | Trigger `RefreshTokenUseCase` if tokens exist |

**Layout spec:** centered `CircularProgressIndicator`, optional app logo `ImageView`, no toolbar.

---

### LoginActivity (interim)

| Property | Value |
|----------|-------|
| **Purpose** | Host `LoginFragment` |
| **Layout** | `activity_auth.xml` — single `FragmentContainerView` |
| **Fragments** | `LoginFragment` |
| **Navigation** | Success → `MainActivity`; register link → `RegisterActivity` |
| **Theme** | `Theme.ChatApp`, EdgeToEdge |

---

### RegisterActivity (interim)

| Property | Value |
|----------|-------|
| **Purpose** | Host `RegisterFragment` |
| **Layout** | `activity_auth.xml` (shared with Login) |
| **Fragments** | `RegisterFragment` |
| **Navigation** | Success → `MainActivity`; login link → `LoginActivity` |

---

### AuthActivity (target)

| Property | Value |
|----------|-------|
| **Purpose** | Single auth host with Jetpack Navigation |
| **Layout** | `activity_auth.xml` + NavHost → `@navigation/nav_auth` |
| **Fragments** | Login, Register, ForgotPassword, ResetPassword, VerifyEmail |
| **Navigation** | Success → `MainActivity` + `finish()` |
| **Status** | Class exists; wire when migrating from interim activities |

---

### MainActivity (canonical: `com.app.chatapp.MainActivity`)

| Property | Value |
|----------|-------|
| **Purpose** | Authenticated app shell |
| **Layout** | `activity_main.xml` (**exists**) |
| **Contains** | `NavHostFragment` + `BottomNavigationView` |
| **Nav graph** | `@navigation/nav_graph` |
| **Theme** | `Theme.ChatApp`, EdgeToEdge |
| **Lifecycle** | Start presence heartbeat on resume; stop on pause (planned) |
| **Toolbar** | Per-fragment via `MaterialToolbar` in layouts |

---

## 8. Fragments

Template for each entry: layout, menu, ViewModel, navigation, API → see §9, §10, §22, §23.

---

### LoginFragment

| Property | Value |
|----------|-------|
| **Layout** | `fragment_login.xml` |
| **ViewModel** | `LoginViewModel` |
| **View IDs** | `email_input`, `password_input`, `login_button`, `google_signin_button`, `register_link`, `loading_indicator`, `error_message` |
| **M3 widgets** | `TextInputLayout` + `TextInputEditText`, `MaterialButton`, `CircularProgressIndicator` |
| **Navigation** | Success → MainActivity; register → RegisterActivity |
| **API** | `POST /auth/login`, `POST /auth/login-google` → §22 |

---

### RegisterFragment

| Property | Value |
|----------|-------|
| **Layout** | `fragment_register.xml` |
| **ViewModel** | `RegisterViewModel` |
| **View IDs** | `email_input`, `username_input`, `password_input`, `register_button`, `login_link`, `loading_indicator`, `error_message` |
| **Field mapping** | `username_input` → backend `displayName` |
| **Navigation** | Success → MainActivity (after login prompt) or LoginActivity |
| **API** | `POST /auth/register` → §22 |

---

### ForgotPasswordFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_forgot_password.xml` |
| **M3** | Single email `TextInputLayout`, submit `MaterialButton` |
| **API** | `POST /auth/password-reset` → 204 |

---

### ResetPasswordFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_reset_password.xml` |
| **Args** | `resetToken` (Safe Args or deep link) |
| **API** | `POST /auth/reset-password` → 204 |

---

### VerifyEmailFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_verify_email.xml` |
| **API** | `POST /auth/verify-email`, `POST /auth/resend-verification` |

---

### HomeFragment (planned — placeholder)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_home.xml` |
| **Purpose** | Welcome + shortcuts to Chat and Search (no backend feed) |
| **M3** | `MaterialCardView` action cards |

---

### ConversationListFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_conversation_list.xml` (**exists**) |
| **ViewModel** | `ConversationListViewModel` |
| **RecyclerView** | `rvConversations` → `ConversationListAdapter` → `item_conversation.xml` |
| **Tabs** | Chats (`type=null`) / Groups (`type=GROUP`) / Workspaces (`type=WORKSPACE`) |
| **FAB** | `fabNewChat` → create conversation flow |
| **Search** | `searchCard` — filter local list (upgrade to `SearchBar`) |
| **Refresh** | `SwipeRefreshLayout` wrapper |
| **States** | loading, empty, error → §23 |
| **API** | `GET /communication/conversations` → §22 |

---

### ConversationDetailFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_conversation_detail.xml` |
| **Args** | `conversationId` |
| **Actions** | Add member, Leave, Open chat |
| **API** | `GET /conversations/{id}`, `POST .../leave`, `POST .../members/{userId}` |

---

### CreateDirectConversationFragment / CreateGroupConversationFragment (planned)

| Property | Value |
|----------|-------|
| **Layouts** | `fragment_create_direct.xml`, `fragment_create_group.xml` |
| **Data** | Friend list from `SocialRepository.getFriends()` |
| **API** | `POST /conversations/direct?with=`, `POST /conversations/group` |

---

### ParticipantManagementFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_participant_management.xml` |
| **RecyclerView** | `ParticipantAdapter` → `item_participant.xml` |

---

### ChatFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_chat.xml` |
| **ViewModel** | `ChatViewModel` |
| **Toolbar** | `MaterialToolbar` — title, avatar, presence |
| **RecyclerView** | `rvMessages` — reverse layout, `MessageAdapter` |
| **Input** | `TextInputLayout` + send `MaterialButton` / `IconButton` |
| **Menu** | `menu_chat.xml` |
| **Polling** | Start on `onResume`, stop on `onPause` |
| **Args** | `conversationId` |
| **API** | Messages CRUD + delivered/read → §22 |

---

### SearchUsersFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_search_users.xml` |
| **ViewModel** | `SearchUsersViewModel` |
| **Search** | `SearchBar` with debounce (300ms) |
| **RecyclerView** | `SearchResultsAdapter` → `item_search_user.xml` |
| **API** | `GET /social/users/search?q=` → §22 |

---

### FriendsListFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_friends_list.xml` |
| **Menu** | `menu_friends.xml` — navigate to friend requests |
| **RecyclerView** | `FriendsListAdapter` → `item_friend.xml` |
| **API** | `GET /social/friends`, `DELETE /social/friends/{id}` |

---

### FriendRequestsFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_friend_requests.xml` |
| **Tabs** | Incoming / Outgoing (`direction` query param) |
| **Items** | `item_friend_request_incoming.xml`, `item_friend_request_outgoing.xml` |
| **API** | `GET/POST /social/friend-requests/*` |

---

### UserProfileFragment (planned — read-only)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_user_profile.xml` |
| **Args** | `userId` |
| **Data** | From search/friend DTO (no profile API) |
| **Actions** | Message, Add/Remove friend, Block, Mute — `bottom_sheet_user_actions.xml` |
| **M3** | `MaterialButton`, `AssistChip` for friend status |

---

### ProfileFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_profile.xml` |
| **Data** | JWT claims (name, email) via `TokenManager` |
| **Links** | Sessions, Linked providers, Logout |

---

### SessionsFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_sessions.xml` |
| **RecyclerView** | `SessionAdapter` → `item_session.xml` |
| **API** | `GET /auth/sessions`, `DELETE /auth/sessions/{id}`, `POST /auth/sessions/revoke-all` |

---

### LinkedProvidersFragment (planned)

| Property | Value |
|----------|-------|
| **Layout** | `fragment_linked_providers.xml` |
| **API** | `GET /auth/providers`, `POST /link/google`, `POST /unlink/google` |

---

## 9. XML Layouts

### Inventory

| Layout | Purpose | Owner | Status |
|--------|---------|-------|--------|
| `activity_main.xml` | Main shell: NavHost + bottom nav | MainActivity | **Exists** |
| `activity_splash.xml` | Splash screen | SplashActivity | Planned |
| `activity_auth.xml` | Auth fragment container | Login/Register/Auth | Planned |
| `fragment_login.xml` | Login form | LoginFragment | Planned |
| `fragment_register.xml` | Register form | RegisterFragment | Planned |
| `fragment_forgot_password.xml` | Password reset request | ForgotPasswordFragment | Planned |
| `fragment_reset_password.xml` | New password entry | ResetPasswordFragment | Planned |
| `fragment_verify_email.xml` | Email verification | VerifyEmailFragment | Planned |
| `fragment_home.xml` | Home placeholder | HomeFragment | Planned |
| `fragment_conversation_list.xml` | Conversation list | ConversationListFragment | **Exists** |
| `fragment_conversation_detail.xml` | Conversation metadata | ConversationDetailFragment | Planned |
| `fragment_create_direct.xml` | Pick friend for DM | CreateDirectConversationFragment | Planned |
| `fragment_create_group.xml` | Group creation form | CreateGroupConversationFragment | Planned |
| `fragment_participant_management.xml` | Add members | ParticipantManagementFragment | Planned |
| `fragment_chat.xml` | Message thread | ChatFragment | Planned |
| `fragment_search_users.xml` | User search | SearchUsersFragment | Planned |
| `fragment_friends_list.xml` | Friends list | FriendsListFragment | Planned |
| `fragment_friend_requests.xml` | Friend requests | FriendRequestsFragment | Planned |
| `fragment_user_profile.xml` | User profile (read-only) | UserProfileFragment | Planned |
| `fragment_profile.xml` | Current user profile | ProfileFragment | Planned |
| `fragment_sessions.xml` | Active sessions | SessionsFragment | Planned |
| `fragment_linked_providers.xml` | OAuth providers | LinkedProvidersFragment | Planned |
| `fragment_auth_login.xml` | Empty placeholder | — | **Deprecated — delete** |
| `view_state_loading.xml` | Loading state | Reusable | Planned |
| `view_state_empty.xml` | Empty state | Reusable | Planned |
| `view_state_error.xml` | Error state + retry | Reusable | Planned |
| `view_state_offline.xml` | Offline banner | Reusable | Planned |
| `view_state_container.xml` | State host with ViewStubs | Reusable | Planned |
| `include_app_toolbar.xml` | Standard toolbar | Reusable | Planned |
| `view_avatar.xml` | Avatar + online dot | Reusable | Planned |
| `view_search_field.xml` | Search input card | Reusable | Planned |
| `bottom_sheet_user_actions.xml` | Block/mute/message | UserProfileFragment | Planned |
| `bottom_sheet_create_conversation.xml` | Direct vs group picker | ConversationListFragment | Planned |
| `bottom_sheet_friend_request_message.xml` | Optional request message | SearchUsersFragment | Planned |
| `dialog_confirm.xml` | Confirmation (merge) | Dialogs | Planned |
| `dialog_loading.xml` | Blocking load (merge) | Dialogs | Planned |

---

## 10. Menus

| Menu | Type | Used by | Items |
|------|------|---------|-------|
| `bottom_navigation_menu.xml` | Bottom nav | MainActivity | Home, Chat, Search, Friend, Profile — **Exists** |
| `menu_conversation_list.xml` | Toolbar overflow | ConversationListFragment | (Mark all read — deferred) |
| `menu_chat.xml` | Toolbar | ChatFragment | Conversation info |
| `menu_friends.xml` | Toolbar | FriendsListFragment | Friend requests |
| `menu_friend_requests.xml` | Toolbar | FriendRequestsFragment | — |
| `menu_user_profile.xml` | Toolbar | UserProfileFragment | Block, Mute |
| `menu_sessions.xml` | Toolbar | SessionsFragment | Revoke all |
| `menu_message_context.xml` | Context / popup | ChatFragment | Edit, Delete, Copy |
| `menu_participant.xml` | Context | ParticipantManagementFragment | Remove (admin) |

---

## 11. Navigation Graphs

| Graph | ID | Start destination | Notes |
|-------|-----|-------------------|-------|
| `nav_graph.xml` | `nav_graph` | `nav_conversation` (fix from `nav_auth`) | Root include host — **Exists** |
| `nav_auth.xml` | `nav_auth` | `loginFragment` | AuthActivity — **Exists (empty)** |
| `nav_home.xml` | `nav_home` | `homeFragment` | Planned |
| `nav_conversation.xml` | `nav_conversation` | `conversationListFragment` | **Exists (empty)** |
| `nav_messaging.xml` | `nav_messaging` | `chatFragment` | **Exists (empty)**; fix id typo |
| `nav_social.xml` | `nav_social` | `searchUsersFragment` | **Exists (empty)** |
| `nav_profile.xml` | `nav_profile` | `profileFragment` | Planned |

### Key Actions (planned)

| Action | From | To |
|--------|------|-----|
| `action_login_to_register` | Login | Register |
| `action_conversationList_to_chat` | ConversationList | Chat |
| `action_conversationList_to_create` | ConversationList | CreateConversation |
| `action_conversationList_to_detail` | ConversationList | ConversationDetail |
| `action_search_to_profile` | SearchUsers | UserProfile |
| `action_friends_to_requests` | FriendsList | FriendRequests |
| `action_profile_to_sessions` | Profile | Sessions |
| `action_global_logout` | Any | (activity → Splash) |

### Safe Args

| Argument | Type | Used by |
|----------|------|---------|
| `conversationId` | String | Chat, Detail, Participants |
| `userId` | String | UserProfile, CreateDirect |
| `messageId` | String | Message edit |
| `resetToken` | String | ResetPassword |
| `verificationToken` | String | VerifyEmail |

---

## 12. Drawables

### Existing

| Drawable | Purpose |
|----------|---------|
| `ic_home.xml` | Bottom nav Home |
| `ic_chat_bubble.xml` | Bottom nav Chat |
| `ic_search.xml` | Bottom nav Search, search fields |
| `ic_group.xml` | Bottom nav Friends |
| `ic_account_circle.xml` | Bottom nav Profile |
| `ic_add.xml` | Generic add |
| `ic_add_2.xml` | FAB new chat |
| `ic_avatar_placeholder.xml` | Default avatar |
| `icon_1.xml` | Legacy placeholder — remove |
| `ic_launcher_foreground.xml` | App icon |
| `ic_launcher_background.xml` | App icon |
| `bottom_nav_color_selector.xml` | Bottom nav tint — in `color/` |

### Planned

| Drawable | Purpose |
|----------|---------|
| `bg_online_circle.xml` | Presence indicator dot |
| `bg_offline_circle.xml` | Offline dot |
| `bg_unread_badge.xml` | Unread count pill |
| `bg_message_sent.xml` | Sent bubble shape |
| `bg_message_received.xml` | Received bubble shape |
| `ic_double_tick.xml` | Read receipt |
| `ic_single_tick.xml` | Delivered receipt |
| `ic_send.xml` | Send message |
| `ic_edit.xml` | Edit message |
| `ic_delete.xml` | Delete |
| `ic_more_vert.xml` | Overflow |
| `ic_logout.xml` | Logout |
| `ic_block.xml` | Block user |
| `ic_mute.xml` | Mute user |
| `ic_back.xml` | Navigation back |
| `ic_empty_conversations.xml` | Empty state |
| `ic_empty_messages.xml` | Empty chat |
| `ic_empty_friends.xml` | Empty friends |
| `ic_error.xml` | Error state |
| `selector_bottom_nav_item.xml` | Ripple/selection |
| `ripple_circle.xml` | Avatar tap ripple |

---

## 13. Themes

| File | Purpose |
|------|---------|
| `values/themes.xml` | Light / base theme — **Exists** |
| `values-night/themes.xml` | Night overrides — **Exists** |

### Base Theme

- **Parent:** `Theme.Material3.DayNight.NoActionBar`
- **Style name:** `Theme.ChatApp` extends `Base.Theme.ChatApp`
- **Edge-to-edge:** enabled in activities via `EdgeToEdge.enable()`

### Dynamic Color

- Apply `DynamicColors.applyToActivitiesIfAvailable()` in `ChatApplication` on API 31+.
- Bool resource: `enable_dynamic_color` (default true on API 31+).

### Widget Themes (planned in `styles.xml`)

| Style | Parent | Use |
|-------|--------|-----|
| `Widget.ChatApp.Button.Primary` | `Widget.Material3.Button` | Primary actions |
| `Widget.ChatApp.Button.Secondary` | `Widget.Material3.Button.OutlinedButton` | Secondary |
| `Widget.ChatApp.TextInput` | `Widget.Material3.TextInputLayout.OutlinedBox` | Forms |
| `Widget.ChatApp.Card` | `Widget.Material3.CardView.Elevated` | List cards |
| `Widget.ChatApp.Toolbar` | `Widget.Material3.Toolbar` | Top app bars |

---

## 14. Colors

### Semantic Tokens (planned — migrate hardcoded layout colors)

| Token | Light | Night | Usage |
|-------|-------|-------|-------|
| `colorPrimary` | M3 primary | M3 primary | FAB, buttons |
| `colorOnPrimary` | white | dark | Text on primary |
| `colorSurface` | `#FFFBFE` | `#1C1B1F` | Screen background |
| `colorOnSurface` | `#1C1B1F` | `#E6E1E5` | Primary text |
| `colorOnSurfaceVariant` | `#49454F` | `#CAC4D0` | Secondary text |
| `colorOutline` | `#79747E` | `#938F99` | Borders |
| `colorError` | `#B3261E` | `#F2B8B5` | Errors |
| `colorOnline` | `#4CAF50` | `#81C784` | Presence online |
| `colorUnreadBadge` | primary | primary | Unread count |

### Existing (`colors.xml`)

| Name | Value | Migration |
|------|-------|-----------|
| `black` | `#FF000000` | → `colorOnSurface` / FAB tint |
| `white` | `#FFFFFFFF` | → `colorOnPrimary` |
| `dark_gray` | `#1f1f1f` | → bottom nav default tint |

**Remove hardcoded** `#F5F5F5`, `#888888`, `#666666` from layouts → theme attrs.

---

## 15. Typography

Define in `typography.xml` (planned) using M3 type scale:

| Style | Size | Weight | Usage |
|-------|------|--------|-------|
| `TextAppearance.ChatApp.HeadlineLarge` | 32sp | 400 | Splash title |
| `TextAppearance.ChatApp.TitleLarge` | 22sp | 500 | Screen headers |
| `TextAppearance.ChatApp.TitleMedium` | 16sp | 500 | Conversation names |
| `TextAppearance.ChatApp.BodyLarge` | 16sp | 400 | Message content |
| `TextAppearance.ChatApp.BodyMedium` | 14sp | 400 | Last message preview |
| `TextAppearance.ChatApp.LabelSmall` | 11sp | 500 | Timestamps, badges |

All text sizes in **sp** for font scaling.

---

## 16. Dimensions

Define in `dimens.xml` (planned):

| Name | Value | Usage |
|------|-------|-------|
| `spacing_xs` | 4dp | Tight gaps |
| `spacing_sm` | 8dp | Icon padding |
| `spacing_md` | 16dp | Screen padding |
| `spacing_lg` | 24dp | Section gaps |
| `spacing_xl` | 32dp | Large margins |
| `avatar_sm` | 40dp | Header avatar |
| `avatar_md` | 56dp | List avatar |
| `avatar_lg` | 72dp | Profile avatar |
| `touch_target_min` | 48dp | Accessibility minimum |
| `corner_sm` | 8dp | Chips |
| `corner_md` | 12dp | Cards, search field |
| `corner_lg` | 16dp | Bottom sheets |
| `elevation_card` | 1dp | List cards |
| `elevation_fab` | 6dp | FAB |

---

## 17. Strings

### Naming: `{feature}_{element}_{qualifier}`

### Existing

| Key | Value |
|-----|-------|
| `app_name` | ChatApp |
| `default_web_client_id` | Injected from `local.properties` at build time |
| `home_label` | Home |
| `chat_label` | Chat |
| `search_label` | Search |
| `friend_label` | Friend |
| `profile_label` | Profile |

### Planned (representative)

| Key | Example value |
|-----|---------------|
| `auth_login_title` | Sign in |
| `auth_email_hint` | Email |
| `auth_password_hint` | Password |
| `auth_login_button` | Log in |
| `auth_google_button` | Continue with Google |
| `auth_register_link` | Create account |
| `auth_error_invalid_credentials` | Invalid email or password |
| `conversation_search_hint` | Search conversations… |
| `conversation_tab_chats` | Chats |
| `conversation_tab_groups` | Groups |
| `conversation_tab_workspaces` | Workspaces |
| `conversation_empty_title` | No conversations yet |
| `conversation_fab_new_chat` | New chat |
| `chat_message_hint` | Type a message… |
| `chat_send` | Send |
| `social_search_hint` | Search users… |
| `social_add_friend` | Add friend |
| `social_request_sent` | Request sent |
| `social_friends_empty` | No friends yet |
| `profile_logout` | Log out |
| `profile_sessions` | Active sessions |
| `error_network` | Network error. Tap to retry. |
| `error_generic` | Something went wrong |
| `action_retry` | Retry |
| `action_cancel` | Cancel |
| `action_confirm` | Confirm |

### Plurals (planned)

| Name | Example |
|------|---------|
| `unread_count` | `%d unread` |
| `member_count` | `%d members` |
| `mutual_friends` | `%d mutual friends` |

---

## 18. RecyclerView Items

| Item layout | Adapter | Owner | Click | Long click | DiffUtil key |
|-------------|---------|-------|-------|------------|--------------|
| `item_conversation.xml` | ConversationListAdapter | ConversationList | Open chat | — | `conversationId`, `updatedAt` |
| `item_message_sent.xml` | MessageAdapter | Chat | — | Context menu | `messageId`, `content`, `status` |
| `item_message_received.xml` | MessageAdapter | Chat | — | — | same |
| `item_search_user.xml` | SearchResultsAdapter | SearchUsers | Open profile | — | `userId` |
| `item_friend.xml` | FriendsListAdapter | FriendsList | Open profile | Remove (dialog) | `userId` |
| `item_friend_request_incoming.xml` | FriendRequestsAdapter | FriendRequests | Accept/Reject | — | `requestId` |
| `item_friend_request_outgoing.xml` | FriendRequestsAdapter | FriendRequests | Cancel | — | `requestId` |
| `item_participant.xml` | ParticipantAdapter | Detail/Management | — | Remove (admin) | `userId` |
| `item_session.xml` | SessionAdapter | Sessions | Revoke | — | `sessionId` |
| `item_linked_provider.xml` | ProvidersAdapter | LinkedProviders | Unlink | — | `providerType` |

### item_conversation.xml (exists as `item_conversation_chat.xml`)

| Widget | ID | Purpose |
|--------|-----|---------|
| ShapeableImageView | `imgAvatar` | Conversation avatar |
| View | `viewOnlineStatus` | Presence dot |
| TextView | `tvName` | Title |
| TextView | `tvLastMessage` | Preview |
| TextView | `tvTime` | Timestamp |
| TextView | `tvUnreadCount` | Unread badge |
| ImageView | `imgStatusTick` | Read receipt icon |

---

## 19. Custom Views

| View | Implementation | Purpose |
|------|----------------|---------|
| AvatarView | `view_avatar.xml` include | Avatar + optional online badge |
| StateContainer | `view_state_container.xml` | Swap loading/empty/error |
| ConversationItemView | Optional Java wrapper | Bind conversation row logic |
| ParticipantItemView | Optional Java wrapper | Bind participant row |

Prefer XML `<include>` over custom Java views unless measurement logic is required.

---

## 20. Reusable Components

| Component | Layout | M3 basis |
|-----------|--------|----------|
| AppToolbar | `include_app_toolbar.xml` | `MaterialToolbar` |
| Loading state | `view_state_loading.xml` | `CircularProgressIndicator` |
| Empty state | `view_state_empty.xml` | Illustration + `MaterialTextView` |
| Error state | `view_state_error.xml` | Message + retry `MaterialButton` |
| Offline banner | `view_state_offline.xml` | `MaterialCardView` strip |
| Search field | `view_search_field.xml` | Card-wrapped input or `SearchBar` |
| Primary button | style ref | `MaterialButton` filled |
| Confirm dialog | builder spec | `MaterialAlertDialogBuilder` |
| User actions sheet | `bottom_sheet_user_actions.xml` | `BottomSheetDialogFragment` |

---

## 21. Backend Mapping

**Base URL:** `/api/v1`  
**Auth header:** `Authorization: Bearer {accessToken}`

### Controllers → Features

| Controller | Feature module | Android status |
|------------|----------------|----------------|
| `AuthController` | authentication | Partial service |
| `FriendsController`, `FriendRequestController`, `UserSearchController` | relationship | Service implemented |
| `BlockingController`, `MutingController` | relationship | Service partial (no list) |
| `ConversationController` | conversation | Not in Android yet |
| `MessageController` | messaging | Not in Android yet |
| `PresenceController` | messaging / shell | Not in Android yet |

### Pagination

Offset-based: `page` (0-indexed) + `size`. Default size 20 (messages 50). Response: `{ items, page, size, totalElements }`; messages add `hasMore`.

### Unsupported Backend Features (do not build UI)

- Profile CRUD API
- List blocks / list mutes
- WebSocket / STOMP
- Push notification registration
- Typing indicators

### Business Rules for UI

- Register returns **no tokens** — user must login separately.
- GET messages **auto-marks** others' messages read — design explicit read calls carefully.
- Send message: include `clientMessageId` (UUID) for idempotency.
- Friend requests list: **PENDING only**.
- Direct conversation creation is **idempotent** (returns existing).
- User search excludes self; includes `friend: boolean` per result.

---

## 22. API Mapping

Paths relative to `BuildConfig.API_BASE_URL` (includes trailing slash). Retrofit paths omit leading slash.

### Authentication

| Screen | Method | Path | Request DTO | Response |
|--------|--------|------|-------------|----------|
| Login | POST | `auth/login` | `LoginRequestDto` | `LoginResponseDto` |
| Register | POST | `auth/register` | `RegisterRequestDto` | `RegisterResponseDto` |
| Refresh | POST | `auth/refresh` | `RefreshRequestDto` | `RefreshResponseDto` |
| Google | POST | `auth/login-google` | `GoogleLoginRequestDto` | `LoginResponseDto` |
| Logout all | POST | `auth/logout-all` | — | 204 |
| Forgot password | POST | `auth/password-reset` | email body | `PasswordResetResponse` |
| Verify OTP | POST | `auth/verify-reset-otp` | requestId + otp | 204 |
| Reset password | POST | `auth/reset-password` | requestId + password | 204 |
| Verify email | POST | `auth/verify-email` | token | 204 |
| Resend verification | POST | `auth/resend-verification` | email | 204 |
| Sessions | GET | `auth/sessions` | page, size | `SessionPageResponse` |
| Revoke session | DELETE | `auth/sessions/{id}` | — | 204 |
| Providers | GET | `auth/providers` | — | `ProvidersListResponse` |

### Social

| Screen | Method | Path | Notes |
|--------|--------|------|-------|
| Search | GET | `social/users/search?q=` | Backend path; align Android `SocialService` |
| Send request | POST | `social/friend-requests` | `receiverId`, optional `message` |
| List requests | GET | `social/friend-requests?direction=` | incoming/outgoing |
| Accept/Reject | POST | `social/friend-requests/{id}/accept\|reject` | |
| Friends | GET | `social/friends` | Paginated |
| Remove friend | DELETE | `social/friends/{userId}` | |
| Block | POST | `social/blocks` | |
| Mute | POST | `social/mutes` | |

**Note:** Current `SocialService` uses `social/search` — update to match backend `social/users/search` during implementation.

### Conversations

| Screen | Method | Path |
|--------|--------|------|
| List | GET | `communication/conversations?page&size&type` |
| Detail | GET | `communication/conversations/{id}` |
| Direct create | POST | `communication/conversations/direct?with={userId}` |
| Group create | POST | `communication/conversations/group` |
| Add member | POST | `communication/conversations/{id}/members/{userId}` |
| Leave | POST | `communication/conversations/{id}/leave` |

### Messages

| Screen | Method | Path |
|--------|--------|------|
| Send | POST | `communication/conversations/{id}/messages` |
| List | GET | `communication/conversations/{id}/messages?page&size` |
| Edit | PUT | `communication/conversations/{id}/messages/{messageId}` |
| Delete | DELETE | `communication/conversations/{id}/messages/{messageId}` |
| Delivered | POST | `.../messages/{messageId}/delivered` |
| Read | POST | `.../messages/{messageId}/read` |

### Presence

| Event | Method | Path |
|-------|--------|------|
| App foreground | POST | `communication/presence/online` |
| Background | POST | `communication/presence/offline` |
| Heartbeat | POST | `communication/presence/heartbeat` |
| Query user | GET | `communication/presence/{userId}` |

---

## 23. UI State

### Pattern

Each ViewModel exposes `LiveData<{Feature}State>`:

```java
// Common sealed-style pattern (Java enum + data class)
public class LoginState {
    public enum Status { IDLE, LOADING, SUCCESS, ERROR }
    public final Status status;
    public final String errorMessage;
}
```

### State Matrix

| Fragment | State class | Loading | Empty | Error | Offline |
|----------|-------------|---------|-------|-------|---------|
| SplashActivity | `SplashState` | ✓ Initializing | — | — | — |
| LoginFragment | `LoginState` | ✓ | — | ✓ inline | — |
| RegisterFragment | `RegisterState` | ✓ | — | ✓ inline | — |
| ConversationListFragment | `ConversationListState` | ✓ | ✓ | ✓ retry | ✓ banner |
| ChatFragment | `ChatState` | ✓ | ✓ | ✓ + failed msgs | ✓ queue |
| SearchUsersFragment | `SearchState` | ✓ | ✓ | ✓ | ✓ |
| FriendsListFragment | `FriendsListState` | ✓ | ✓ | ✓ | ✓ |
| FriendRequestsFragment | `FriendRequestsState` | ✓ | ✓ | ✓ | — |

### Message Send States (Chat)

| Status | UI |
|--------|-----|
| SENDING | Opacity 0.7, no tick |
| SENT | Single tick |
| DELIVERED | Double tick gray |
| READ | Double tick primary |
| FAILED | Error icon + tap to retry |

---

## 24. Design Rules

### Material Components by Screen Type

| Screen type | Required M3 components |
|-------------|------------------------|
| Form | `TextInputLayout`, `MaterialButton`, inline error text |
| List | `RecyclerView`, `SwipeRefreshLayout`, empty state include |
| Chat | `MaterialToolbar`, reverse `RecyclerView`, `TextInputLayout`, `IconButton` send |
| Search | `SearchBar` or search card, debounced query |
| Profile | `ShapeableImageView`, `MaterialButton`, `AssistChip` status |
| Confirm destructive | `MaterialAlertDialogBuilder` |
| Secondary actions | `BottomSheetDialogFragment` |

### Accessibility

- `contentDescription` on all icon-only controls.
- Minimum 48dp touch targets.
- Form errors via `TextInputLayout` (not color alone).
- TalkBack order on messages: sender → time → content → status.
- Use `paddingStart`/`End` for RTL.
- Contrast ≥ 4.5:1 for body text.

### Responsive

| Breakpoint | Behavior |
|------------|----------|
| Phone | Single pane, bottom nav |
| sw600dp tablet | `NavigationRail` replaces bottom nav; list+detail master-detail for chat |
| Landscape | Optional two-pane on sw600dp+ |
| Night | `values-night/` theme overrides |

### Dark Mode

All colors via theme attrs — no hardcoded hex in layouts.

---

## 25. Naming Convention

| Resource | Pattern | Example |
|----------|---------|---------|
| Activity layout | `activity_{name}.xml` | `activity_main.xml` |
| Fragment layout | `fragment_{name}.xml` | `fragment_chat.xml` |
| Item layout | `item_{name}.xml` | `item_message_sent.xml` |
| Include | `include_{name}.xml` | `include_app_toolbar.xml` |
| View / state | `view_{name}.xml` | `view_state_empty.xml` |
| Bottom sheet | `bottom_sheet_{name}.xml` | `bottom_sheet_user_actions.xml` |
| Drawable icon | `ic_{name}.xml` | `ic_send.xml` |
| Drawable bg | `bg_{name}.xml` | `bg_message_sent.xml` |
| Selector | `selector_{name}.xml` | `selector_bottom_nav_item.xml` |
| Menu | `menu_{name}.xml` | `menu_chat.xml` |
| Nav graph | `nav_{feature}.xml` | `nav_conversation.xml` |
| View ID | `{type}_{name}` | `btn_login`, `rv_messages`, `til_email` |
| Fragment class | `{Name}Fragment` | `ChatFragment` |
| ViewModel | `{Name}ViewModel` | `ChatViewModel` |

---

## 26. Implementation Roadmap

### Phase 1 — Theme & Auth (Weeks 1–2)

- [x] Dagger, Retrofit, OkHttp, Room, encrypted tokens
- [x] Auth repository, interceptors, use cases
- [x] SplashActivity, LoginFragment, RegisterFragment (logic)
- [ ] Auth layouts: splash, auth shell, login, register
- [ ] Register `ChatApplication` in manifest
- [ ] Replace Firebase web client ID placeholder
- [ ] Forgot / verify / reset password UI
- [ ] Unit tests for auth use cases

### Phase 2 — Shell & Social (Weeks 3–5)

- [x] Social repository, service, Room cache
- [ ] Wire MainActivity navigation + bottom nav
- [ ] Add `navigation-ui` dependency
- [ ] SearchUsers, FriendsList, FriendRequests fragments
- [ ] UserProfile (read-only) + block/mute bottom sheet
- [ ] ProfileFragment (JWT read-only)
- [ ] Fix `SocialService` search path to backend contract

### Phase 3 — Conversations (Weeks 6–7)

- [ ] Conversation module (repository, service, Room)
- [ ] Finalize `fragment_conversation_list.xml` (fix `layout_mx` typo)
- [ ] Rename `item_conversation_chat.xml` → `item_conversation.xml`
- [ ] Conversation detail, create direct/group, participants
- [ ] Populate `nav_conversation.xml`

### Phase 4 — Messaging (Weeks 8–10)

- [ ] Message repository, service, Room
- [ ] ChatFragment + message items + polling
- [ ] Read receipts, failed send retry
- [ ] Populate `nav_messaging.xml`
- [ ] Presence heartbeat in MainActivity

### Phase 5 — Polish (Weeks 11–12)

- [ ] AuthActivity migration (replace Login/Register activities)
- [ ] Dynamic color, tablet NavigationRail
- [ ] Accessibility audit
- [ ] Animations (shared axis, chat slide)
- [ ] Instrumentation tests for critical flows
- [ ] Remove deprecated `presentation.activity.MainActivity` stub

---

## Appendix A: Development Environment

> Full environment setup: see [docs/development/android-setup.md](../development/android-setup.md) (pointer to this appendix).

### Prerequisites

| Tool | Version |
|------|---------|
| Android Studio | Latest stable |
| Java | 11 (project); JDK 21+ for Android Studio itself |
| Android SDK | Min API 24, Target API 36 |
| Git | Any recent |

### Open Project

1. Clone repository.
2. Android Studio → **Open** → `chat-app/android/`.
3. Wait for Gradle sync.

### Backend Connection

| Environment | URL |
|-------------|-----|
| Current (ngrok) | `https://***REMOVED_NGROK_ENDPOINT***/` |

Configured in `android/gradle.properties`:

```properties
chatappApiBaseUrl=https://***REMOVED_NGROK_ENDPOINT***/
```

And in `android/app/build.gradle.kts` (fallback):

```kotlin
buildConfigField("String", "API_BASE_URL", "\"https://***REMOVED_NGROK_ENDPOINT***/\"")
```

Release builds should override via build type or flavor.

### Firebase / Google Sign-In

1. Create Firebase project; add Android app (`com.app.chatapp`).
2. Download `google-services.json` → `android/app/`.
3. Add `google.web_client_id=YOUR_WEB_CLIENT_ID` to `android/local.properties` (see `local.properties.example` for reference). This ID is injected into resources at build time via Gradle.

### Run

1. Start backend on port **8081**.
2. Run app on emulator or device.
3. Launcher: `SplashActivity`.

### Troubleshooting

| Issue | Fix |
|-------|-----|
| Network error | Verify the backend URL in `gradle.properties` matches the running server/tunnel |
| Google Sign-In fails | Check web client ID and SHA-1 in Firebase |
| Dagger NPE | Register `ChatApplication` in manifest |
| Gradle sync fails | JDK 11+; invalidate caches |

---

## Appendix B: Feature Quick Index

| I need to modify… | Go to |
|-------------------|-------|
| **Login** | §3.1 → §8 LoginFragment → §9 `fragment_login.xml` → §22 auth/login → `LoginViewModel` |
| **Register** | §3.1 → §8 RegisterFragment → §9 `fragment_register.xml` → §22 auth/register |
| **Chat list** | §3.3 → §8 ConversationListFragment → §9 `fragment_conversation_list.xml` → §18 `item_conversation.xml` |
| **Chat messages** | §3.4 → §8 ChatFragment → §9 `fragment_chat.xml` → §18 message items → §22 messages API |
| **Search users** | §3.2 → §8 SearchUsersFragment → §22 social search |
| **Friends** | §3.2 → §8 FriendsListFragment → §22 social/friends |
| **Friend requests** | §3.2 → §8 FriendRequestsFragment → §22 friend-requests |
| **User profile** | §8 UserProfileFragment → §20 bottom sheet → block/mute API |
| **My profile / logout** | §8 ProfileFragment → §22 sessions/providers |
| **Navigation** | §6 → §11 nav graphs → §10 menus |
| **Theme / colors** | §13 → §14 → §15 → §16 |
| **New drawable** | §12 → §25 naming |
| **Backend contract** | §21 → [docs/api/](../api/) |

---

## Appendix C: Existing vs Planned Resources

### Exists today (30 files under `res/`)

| Category | Count | Files |
|----------|-------|-------|
| Layouts | 4 | `activity_main`, `fragment_conversation_list`, `item_conversation_chat`, `fragment_auth_login` (deprecated) |
| Drawables | 11 | See §12 Existing |
| Navigation | 5 | `nav_graph`, `nav_auth`, `nav_social`, `nav_conversation`, `nav_messaging` (stubs) |
| Menu | 1 | `bottom_navigation_menu` |
| Values | 3 | `colors`, `strings`, `themes` (+ night themes) |
| Color selector | 1 | `bottom_nav_color_selector` |

### Java implementation status

| Package | Classes | Presentation |
|---------|---------|--------------|
| authentication | 22 | 2 fragments, 3 viewmodels |
| relationship | 31 | None |
| conversation | 0 | Layout prototype only |
| messaging | 0 | Nav stub only |
| core + shared | 27 | — |

---

*This document supersedes all prior Android design documentation. If code and this document conflict during implementation, update code to match this SSOT or amend this document in the same PR.*
