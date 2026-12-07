# JavaDoc Standard

## Scope

JavaDoc is required for every source-level Java type, field, constructor, and method in both `backend/src/main/java/` and `android/app/src/main/java/`. This includes public, protected, package-private, and private declarations. Lombok-generated members are not source declarations and are not documented separately.

## Required content

- **Type:** responsibility, invariants, lifecycle or ownership constraints, and relevant architectural role.
- **Field:** meaning, units or format where applicable, nullability, mutability, and ownership/threading constraints where relevant.
- **Constructor:** initialization behavior and required dependencies; document each parameter.
- **Method:** behavior and side effects, preconditions, postconditions, parameter meaning, return value, and exceptions that callers are expected to handle.
- **Generic types:** document type parameters with `@param <T>`.

Use `@param`, `@return`, `@throws`, `@see`, and `@since` where they add useful contract information. Do not add tags that merely repeat the signature. Avoid comments such as “Gets the name” when the contract can explain what the name represents and when it is available.

## Style

```java
/**
 * Loads a page of messages visible to an active conversation participant.
 *
 * <p>The returned page is ordered according to the repository's message
 * ordering contract. This method does not establish a real-time subscription.
 *
 * @param conversationId identifier of the conversation to query
 * @param page zero-based page index
 * @param size maximum number of messages requested
 * @return the requested page and pagination metadata
 * @throws IllegalArgumentException if the page index or page size is invalid
 */
```

For fields and constructors, explain the field's role or constructor's initialization contract rather than paraphrasing the identifier. Keep documentation synchronized with behavior changes.

## Completion criteria

1. Every Java type has a type-level JavaDoc block.
2. Every declared field has a JavaDoc block immediately above its declaration (or above its declaration group when the group has one shared meaning).
3. Every declared constructor and method has JavaDoc with complete parameter, return, and exception contracts where applicable.
4. No placeholder comments, copied signatures, or undocumented `TODO` statements are counted as completion.
5. Run backend and Android compilation/tests after documentation-only changes; run API/documentation generation where configured.

## Current baseline

The source tree contains 208 backend Java files and 137 Android Java files. A simple source scan found seven `/**` comment blocks across both main-source trees and approximately 2,175 public/protected declarations. These are baseline indicators only: the declaration count is heuristic and does not count private/package-private members, while the comment count does not prove that any declaration is adequately documented. Full JavaDoc coverage is therefore not yet achieved.
