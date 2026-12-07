# Development Requirements

## Backend

- Java 21 or later
- Gradle wrapper included in `backend/` (or compatible system Gradle)
- Docker Engine/Desktop with Docker Compose plugin
- Git
- Network access to resolve Gradle/Maven dependencies during the first build

## Android

- Android Studio compatible with the Android Gradle Plugin version in the repository
- Android SDK and platform/build tools required by `android/app/build.gradle.kts`
- JDK version supported by the Android Gradle Plugin (use Android Studio's configured Gradle JDK)
- An emulator or physical Android device

## Future Flutter client

The `flutter/` directory is a placeholder only. Flutter SDK requirements will be documented when the application is scaffolded.

## Local configuration

Copy `backend/.env.template` to `backend/.env` and configure local secrets/services. Configure Android-specific values through Gradle properties, environment variables, or the ignored `android/local.properties` file. Never commit credentials, private keys, service-account files, or user-uploaded runtime data.
