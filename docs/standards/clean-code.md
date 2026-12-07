# Clean Code and Architecture Standards

**Status:** Active engineering direction  
**Primary reference:** Robert C. Martin, *Clean Code* and *Clean Architecture*  
**Applies to:** Backend Java and Android Java source

These standards guide incremental refactoring. They do not authorize changing externally observable behavior without tests and compatibility review.

## 1. Naming

- Use intention-revealing names. A name should explain why a symbol exists, what it represents, and how it is used.
- Use nouns or noun phrases for types and values; use verb phrases for methods.
- Avoid unexplained abbreviations, generic names such as \`Manager\`, \`Helper\`, or \`Util\`, and misleading names.
- Use \`UpperCamelCase\` for classes and interfaces, \`lowerCamelCase\` for methods and fields, and \`UPPER_SNAKE_CASE\` for constants.
- Do not rename public API fields, JSON properties, database columns, Android resources, or persisted enum values without an explicit compatibility and migration plan.

## 2. Functions and methods

- Keep methods focused on one level of abstraction.
- Prefer small methods with explicit inputs and outputs.
- Avoid boolean mode parameters when separate intention-revealing methods are clearer.
- Limit side effects and make them visible in the method contract.
- Avoid hidden temporal coupling and mutable shared state.
- Validate input at system boundaries; keep domain invariants in the domain model.

## 3. Classes and responsibilities

- A class should have one reason to change.
- Group behavior with the data and invariants it owns.
- Avoid application services that coordinate unrelated use cases or accumulate unrelated dependencies.
- Prefer composition and explicit interfaces over inheritance used only for code reuse.
- Keep DTOs, persistence entities, domain models, and transport events distinct where their lifecycles or contracts differ.

## 4. Dependency direction

The backend is a modular monolith. Within a bounded context, dependencies should point toward domain policy:

- Presentation translates transport input/output and delegates to application use cases.
- Application coordinates a use case and depends on domain abstractions.
- Domain contains business policy and should not depend on Spring MVC, JPA, Redis, RabbitMQ, or other infrastructure frameworks.
- Infrastructure implements persistence, messaging, and external-system adapters.

Cross-context dependencies must be explicit and narrow. Avoid direct access to another context's persistence implementation. Do not introduce a new module boundary or abstraction unless it protects a meaningful policy or change boundary.

Android should keep UI concerns in presentation, business/use-case coordination outside view classes, and network/persistence details behind repository or service abstractions. Platform lifecycle and threading constraints must be explicit.

## 5. Error handling

- Use domain-specific or application-specific exceptions where they communicate a meaningful failure condition.
- Translate exceptions to HTTP responses at the presentation boundary.
- Do not swallow broad exceptions or return success-shaped values after failures.
- Log diagnostic context once at the appropriate boundary; never log passwords, tokens, or other secrets.
- Preserve stable API error contracts unless a versioned change is approved.

## 6. Configuration and security

- Externalize environment-specific values.
- Never commit credentials, private keys, access tokens, or production secrets.
- Do not use a known default JWT signing key outside isolated tests.
- Prefer explicit, validated configuration over hidden fallback values.
- Keep local development defaults separate from production configuration.
- Use database migrations as the schema-change history; avoid unreviewed runtime schema mutation.

## 7. Tests and refactoring

- Preserve behavior with characterization tests before restructuring legacy code.
- Test domain rules without Spring or Android framework dependencies where practical.
- Test adapters and integrations at their boundaries.
- Keep tests deterministic and independent of execution order.
- Refactor in small, reviewable changes; run the narrowest relevant tests first, then the complete suite.
- Do not claim a build or test passed unless it was actually executed.

## 8. Documentation

- JavaDoc is required for every declared Java type, field, constructor, and method in production source, including private members.
- JavaDoc must be written in English and explain contracts, invariants, side effects, nullability, units, and failure modes where relevant.
- Do not generate placeholder JavaDoc that merely repeats a symbol name or signature.
- Keep API documentation and architecture records synchronized with implementation.

## 9. Compatibility and migration

Before changing an endpoint, JSON field, database schema, token claim, Android navigation contract, or persisted value:

1. Identify all known consumers.
2. Record the compatibility impact.
3. Add or update tests.
4. Provide a migration or compatibility adapter where necessary.
5. Update API and operational documentation.
