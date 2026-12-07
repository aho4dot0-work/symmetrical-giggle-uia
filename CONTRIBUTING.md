# Contributing Guidelines

Thank you for your interest in contributing to this project.

This repository is maintained by Rango Udi (@rango-udi). Contributions are welcome and are reviewed according to the guidelines below.

---

# Project Ownership

The GitHub repository is administered by Rango Udi (@rango-udi), who directs its architecture, roadmap, releases, and acceptance of changes. Rango Udi claims copyright only in original project materials that Rango Udi created or lawfully owns, as described in `COPYRIGHT`.

Repository administration and access do not, by themselves, transfer copyright. Contributors retain any rights they hold in their contributions unless a separate written assignment says otherwise. Contributions accepted into this project are distributed under the applicable project license, currently GNU GPL v3, subject to the contributor's rights and any applicable third-party terms. See `LICENSE` and `COPYRIGHT`.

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

The repository owner, Rango Udi (@rango-udi), retains final project decision-making authority regarding:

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
* The contribution may be modified and redistributed under the applicable license terms.
* Any copyright assignment must be made separately in writing by the relevant rights holder.

Contributors retain authorship and any copyright they hold in their individual contributions. Repository administration does not automatically transfer those rights.

---

# Code Review

All changes are subject to review.

Rango Udi (@rango-udi), as repository owner, may:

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

Contributors who provide meaningful improvements may be acknowledged in project documentation, release notes, or contributor lists at the discretion of Rango Udi (@rango-udi).

Thank you for helping improve the project.
