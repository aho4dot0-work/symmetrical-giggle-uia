# ADR-0001: Keep the Backend as a Modular Monolith

**Status:** Accepted  
**Date:** 2026-12-08

## Context

The repository contains one Spring Boot application with a shared runtime, build, security boundary, and database migration history. Backend source is organized by business capability, including identity, social, communication, engagement, and shared infrastructure concerns.

Splitting these capabilities into independently deployed services would add network contracts, distributed transaction concerns, deployment topology, observability requirements, and operational overhead before those boundaries have been proven.

## Decision

Keep the backend as a modular monolith. Organize source by bounded context and layer, and enforce dependency direction within each context.

The current top-level package layout includes:

- \`identity\`: authentication and user account lifecycle.
- \`social\`: friend relationships, discovery, blocking, and muting.
- \`communication\`: conversations, messages, and presence.
- \`engagement\`: notification capabilities.
- \`api\`, \`config\`, and \`shared\`: cross-cutting API, configuration, and shared infrastructure.

Within a context, use presentation, application, domain, and infrastructure/persistence responsibilities. Keep domain policy independent from framework and persistence details where practical.

## Alternatives considered

- **Microservices now:** Rejected because independent deployment and data ownership boundaries have not been established strongly enough to justify distributed-system complexity.
- **Unstructured layered monolith:** Rejected because it allows unrelated business capabilities to become coupled through global service and repository packages.

## Consequences

Positive:

- One deployable backend and a simpler local development environment.
- Clearer feature ownership and bounded-context boundaries.
- Easier transactional consistency for workflows that share the database.
- A future service extraction remains possible if a context demonstrates a real need.

Trade-offs:

- Package boundaries must be protected through code review and automated architecture tests.
- A shared database and runtime can still create coupling if contexts access one another's persistence implementations.
- The application remains a single deployment and scaling unit.

## Implementation guidance

Do not introduce a new abstraction solely to imitate microservices. Keep cross-context calls explicit, prefer domain/application interfaces over direct access to another context's JPA repositories, and add architecture tests before enforcing package rules broadly.

## Verification

The repository currently has one Spring Boot application entry point and feature-oriented packages. Dependency-direction compliance has not yet been measured with an architecture test.
