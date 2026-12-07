# Contributing Guidelines

Thank you for your interest in contributing to this project.

This repository is maintained as a personal software project owned and directed by the Author (AIO). Contributions are welcome, but all contributors must follow the guidelines below.

---

# Project Ownership

This repository, its architecture, source code, documentation, specifications, implementation plans, database designs, API contracts, and all related intellectual property remain the exclusive property of the Author (AIO).

Contributions do not grant ownership, co-ownership, licensing authority, trademark rights, or project governance rights unless explicitly agreed upon in writing.

Repository access should not be interpreted as a transfer of intellectual property rights.

---

# Contribution Philosophy

Contributors are encouraged to:

* Report bugs
* Suggest improvements
* Submit pull requests
* Improve documentation
* Add tests
* Refactor existing code where appropriate

All contributions are reviewed before acceptance.

Submission of a contribution does not guarantee inclusion in the project.

---

# Architectural Authority

The Author (AIO) retains final decision-making authority regarding:

* System architecture
* Domain modeling
* API design
* Database schema
* Technology stack
* Coding standards
* Project roadmap
* Release planning

Architectural consistency takes priority over individual preferences.

---

# Pull Request Process

Before submitting a Pull Request:

1. Ensure the code builds successfully.
2. Follow existing project conventions.
3. Keep changes focused and scoped.
4. Update documentation when necessary.
5. Avoid unrelated refactoring.
6. Include a clear description of the change.

Pull requests may be rejected if they:

* Violate project architecture
* Introduce unnecessary complexity
* Reduce maintainability
* Conflict with project direction

---

# Branching Strategy

Recommended branch naming:

feature/<feature-name>

bugfix/<issue-name>

refactor/<module-name>

docs/<document-name>

Examples:

feature/google-auth

feature/friend-request

bugfix/token-refresh

docs/api-documentation

---

# Commit Convention

Use Conventional Commits.

Examples:

feat(auth): add google sign in support

fix(messaging): resolve duplicate message creation

refactor(conversation): simplify member validation

docs(api): update authentication endpoints

---

# Coding Standards

General principles:

* Java 21
* Spring Boot 3
* Domain-Driven Design (DDD)
* Layered Architecture
* Feature-First Modular Structure

Business rules belong in the Domain Layer.

Application Layer should orchestrate use cases only.

Infrastructure should depend on Domain abstractions.

---

# Intellectual Property

By submitting code, documentation, designs, specifications, diagrams, or any other contribution to this repository, contributors acknowledge that:

* They have the legal right to submit the contribution.
* The contribution does not infringe third-party rights.
* The contribution may be modified, redistributed, relicensed, or removed by the Author (AIO).
* Ownership of the repository remains exclusively with the Author (AIO).

Contributors retain authorship of their individual contributions but do not acquire ownership of the repository itself.

---

# Code Review

All changes are subject to review.

The Author (AIO) may:

* Request modifications
* Reject contributions
* Rework submitted code
* Reorganize implementations
* Replace contributed solutions

to maintain architectural consistency.

---

# Security Issues

Do not disclose security vulnerabilities publicly.

Report security-related concerns privately to the repository owner.

---

# Acknowledgements

Contributors who provide meaningful improvements may be acknowledged in project documentation, release notes, or contributor lists at the discretion of the Author (AIO).

Thank you for helping improve the project.
