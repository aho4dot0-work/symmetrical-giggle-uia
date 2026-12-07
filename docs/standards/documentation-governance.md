# Documentation Governance

**Status:** Active standard  
**Applies to:** Repository documentation, architecture records, API references, development guides, and reports  
**Default language:** English

## 1. Purpose

This standard keeps project documentation accurate, navigable, reviewable, and aligned with the checked-in implementation. Documentation is part of the deliverable: it must describe behavior and decisions without presenting proposals as completed features.

## 2. Source-of-truth hierarchy

When two sources disagree, use this order:

1. Executable source code, configuration, database migrations, and automated tests for claims about current behavior.
2. Accepted Architecture Decision Records (ADRs) for approved design decisions and intended constraints.
3. Maintained architecture, API, and development guides.
4. Implementation plans and audit reports, which describe a point-in-time assessment.
5. Archived and superseded documents, which are historical evidence only.

A design document does not prove that a feature has been implemented. A dependency declaration does not prove that the corresponding integration is active. A test plan does not prove that the tests exist or pass.

## 3. Documentation categories and locations

| Category | Location | Content |
|---|---|---|
| Repository entry point | Root \`README.md\` | Scope, platform layout, quick navigation |
| Onboarding | \`GETTING_STARTED.md\`, \`docs/getting-started/\` | Prerequisites, setup and first run |
| Architecture | \`docs/architecture/\` | Current architecture, boundaries and ADRs |
| API | \`docs/api/\` | HTTP contract, authentication, payloads and examples |
| Development | \`docs/development/\` | Build, test, debug and release procedures |
| Standards | \`docs/standards/\` | Coding, documentation and review rules |
| Platform guidance | \`docs/android/\`, \`docs/platform-guides/\` | Platform-specific implementation guidance |
| Reports | \`docs/reports/\` | Dated audits, validation and implementation reports |
| Archive | \`docs/archive/\` | Superseded or historical material |

Use lowercase kebab-case for new Markdown filenames, except established conventional files such as \`README.md\`, \`CONTRIBUTING.md\`, and \`LICENSE\`. Do not rename existing documents solely for cosmetic consistency if doing so would create widespread broken links; normalize names when the document is materially revised.

## 4. Required content by document type

### Architecture documents

State the scope, status, context, constraints, current implementation, target behavior, and links to related decisions. Separate "implemented" from "planned" behavior explicitly.

### Architecture Decision Records

Use the template in \`docs/architecture/decisions/README.md\`. An ADR records one decision. Do not silently rewrite an accepted decision; supersede it with a new ADR and link both records.

### API references

Verify paths and HTTP methods against controller mappings. Verify authentication against security configuration. Verify request/response fields against DTOs and validation annotations. Verify status codes and examples against implementation and tests. Mark any unverified section as requiring validation.

### Development guides

List prerequisites, exact working directory, commands, expected result, platform differences, and common failure modes. Do not include real secrets, private endpoints, or personal credentials.

### Reports

Include the assessment date, source revision where available, scope, evidence, findings, limitations, and remediation status. A report must not be labelled "complete" unless its stated exit criteria were checked.

## 5. Status vocabulary

Use these status labels consistently:

- **Implemented:** Present in the current source and supported by appropriate tests.
- **Partially implemented:** Some components exist, but the complete user-visible or system behavior is not available.
- **Accepted / pending implementation:** The design decision is approved, but implementation is not complete.
- **Proposed:** Under consideration; not approved.
- **Verified:** The stated validation command or check was executed successfully, with its environment recorded.
- **Not verified:** The check was not run or its result is unavailable.
- **Deprecated:** Still present but should not be used for new work.
- **Historical:** Retained for context; not a current instruction.

Do not use "done", "complete", or "production-ready" as substitutes for evidence.

## 6. Writing and formatting

- Use concise, literal headings and descriptive link text.
- Prefer one concept per paragraph and tables for compact comparisons.
- Use fenced code blocks with a language identifier.
- Use ISO dates (\`YYYY-MM-DD\`) for dates in maintained documents.
- Explain acronyms at first use unless they are standard in the immediate context.
- Use consistent terminology for bounded contexts, layers, API resources, and platform directories.
- Keep examples runnable and clearly label placeholders.
- Do not include secrets, personal data, or real production credentials.
- Avoid decorative emoji, vague claims, and duplicate copies of the same instructions.

## 7. Links and maintenance

- Prefer relative links for files within this repository.
- Verify links whenever a document is added, renamed, or moved.
- Update the relevant index and cross-references in the same change.
- Keep one canonical location for each maintained instruction; link to it rather than copying it.
- Mark superseded documents and point to their replacement.
- Review onboarding and API documentation whenever the corresponding build, configuration, controller, DTO, or security behavior changes.

## 8. Review checklist

Before merging a documentation change, verify:

1. Claims match the current source or are explicitly labelled as target/proposal.
2. Commands and paths match the repository.
3. Relative links resolve.
4. Examples contain placeholders rather than credentials.
5. The document is linked from the appropriate index.
6. The change records any validation that was not possible.
