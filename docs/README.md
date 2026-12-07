# Documentation Index

This directory contains the maintained technical documentation for the Chat Application. It is organized by purpose: architecture, API contracts, development procedures, platform guidance, standards, and historical project records.

## Start here

- [Repository README](../README.md) — project scope and top-level navigation
- [Getting Started](../GETTING_STARTED.md) — local environment and startup
- [Newcomer Guide](getting-started/newcomer-guide.md) — project orientation
- [Requirements](getting-started/requirements.md) — documented requirements
- [Environment Setup](getting-started/setup.md) — development environment setup

## Architecture

- [Architecture Overview](architecture/overview.md) — system shape and domain boundaries
- [Current Implementation Baseline](architecture/current-state.md) — verified state of the checked-in source
- [Bounded Contexts](architecture/bounded-contexts.md) — domain responsibilities and vocabulary
- [Repository Structure](architecture/project-structure.md) — directory and platform boundaries
- [Real-time Messaging](architecture/realtime-messaging.md) — accepted WebSocket target and migration contract
- [Architecture Decision Records](architecture/decisions/) — durable design decisions

## API

- [API Index](api/README.md)
- [Identity API](api/identity-api.md)
- [Social API](api/social-api.md)
- [Communication API](api/communication-api.md)

API documents are maintained references. Before relying on an endpoint, authentication rule, payload, or status code, verify it against the current controller, DTO, security configuration, tests, and generated OpenAPI document.

## Development and quality

- [JavaDoc Standard](development/java-documentation.md) — documentation requirements for Java declarations
- [Testing Guide](development/testing.md) — backend and Android test locations and commands
- [Android Setup](development/android-setup.md)
- [Development Scripts](../scripts/README.md)
- [Documentation Governance](standards/documentation-governance.md)
- [Clean Code Standards](standards/clean-code.md)

## Platform guidance

- [Android Design Guide](android/DESIGN.md)
- [Windows Development Guides](platform-guides/windows/)

The root-level \`flutter/\` directory is reserved for a future independent Flutter client. Flutter-specific setup instructions will be added when that application is scaffolded.

## Reports and historical records

- [Reports and Audits](reports/)
- [Archive](archive/)

Reports are point-in-time records, not automatically current implementation specifications. Where a report conflicts with the checked-in code or a current architecture decision, the current source and accepted decision record take precedence.

## Documentation contribution rules

All maintained documentation must follow [Documentation Governance](standards/documentation-governance.md). In particular, distinguish implemented behavior from proposed design, keep relative links valid, and update the relevant index when adding or moving a document.
