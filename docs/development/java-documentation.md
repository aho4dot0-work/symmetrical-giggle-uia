# JavaDoc Standard

**Status:** Required for production Java source  
**Language:** English  
**Scope:** Backend and Android production Java

## 1. Scope

JavaDoc is required for every source-level Java type, field, constructor, and method in:

- \`backend/src/main/java/\`
- \`android/app/src/main/java/\`

This includes public, protected, package-private, and private declarations. Document record components and enum constants. Lombok-generated members are not source declarations and are not documented separately. Test code should document non-obvious fixtures, helpers, and test contracts, but the production coverage requirement is the release criterion.

## 2. Required content

- **Type:** Responsibility, invariants, lifecycle/ownership constraints, and architectural role.
- **Field:** Meaning, units or format, nullability, mutability, and ownership/threading constraints where relevant.
- **Constructor:** Initialization behavior and required dependencies; document every parameter.
- **Method:** Behavior and side effects, preconditions, postconditions, parameter meaning, return value, and exceptions callers are expected to handle.
- **Generic type:** Document type parameters with \`@param <T>\`.
- **Enum constant:** Explain the business meaning and any persistence or wire-contract significance.

Use \`@param\`, \`@return\`, \`@throws\`, \`@see\`, and \`@since\` where they add useful contract information. Do not add tags that merely repeat the signature. Do not document implementation details that are likely to change unless they affect the caller's contract.

## 3. Quality rules

- Explain why a declaration exists and what callers or maintainers may rely on.
- State nullability and units when they are not obvious from the type system.
- Describe thread-safety and lifecycle assumptions for mutable state and callbacks.
- Identify externally observable side effects.
- Document expected exceptions, not every unchecked exception that could theoretically occur.
- Keep JavaDoc synchronized with behavior and API changes.
- Do not use placeholder text such as "This is a class" or "Gets the name".
- Do not copy the method signature into prose.

## 4. Example

\`\`\`java
/**
 * Loads a page of messages visible to an active conversation participant.
 *
 * <p>The returned page follows the repository's stable message ordering
 * contract. This method reads persisted history and does not establish a
 * real-time subscription.
 *
 * @param conversationId identifier of the conversation to query
 * @param page zero-based page index
 * @param size maximum number of messages requested
 * @return the requested page and pagination metadata
 * @throws IllegalArgumentException if the page index or page size is invalid
 */
\`\`\`

## 5. Completion criteria

1. Every production Java type has a type-level JavaDoc block.
2. Every declared field has JavaDoc immediately above its declaration, or above a declaration group only when the group has one shared meaning.
3. Every declared constructor and method has JavaDoc with parameter, return, and exception contracts where applicable.
4. Record components and enum constants are documented.
5. No placeholder, copied-signature, or stale documentation is counted as complete.
6. Backend and Android compile/tests are run after the documentation change; unavailable checks are explicitly reported as not verified.

## 6. Current baseline

The Git tree at \`main\` commit \`748ae06bf14982db075cf86caa94650acad461db\` contains:

| Production source set | Java files |
|---|---:|
| Backend | 208 |
| Android | 137 |
| Total | 345 |

The existing source scan recorded seven \`/**\` blocks across the two production source trees and approximately 2,175 public/protected declarations. These are heuristic indicators, not a complete coverage measurement: the declaration count excludes private/package-private members, and a comment block does not prove adequate documentation.

**Full JavaDoc coverage is not achieved.** Establish a declaration-level baseline with a parser or documentation checker before reporting a percentage. Track coverage by module and review quality manually for domain contracts.
