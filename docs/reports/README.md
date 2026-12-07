# Reports and Audits

This directory contains point-in-time assessments and implementation/validation records. Reports preserve evidence and context; they are not automatically current implementation instructions.

## Categories

### Audits

- [Documentation Audit](audits/documentation-audit.md)
- [Scripts Audit](audits/scripts-audit.md)
- [Windows PowerShell Audit](audits/windows-powershell-audit.md)
- [Repository Hygiene Audit](audits/repository-hygiene-audit.md)
- [Repository Structure Audit](audits/repository-structure-audit.md)

### Implementation reports

- [Phase 1: Documentation Restructuring](implementation/phase-1-documentation.md)
- [Phase 2: Windows PowerShell Support](implementation/phase-2-windows.md)
- [Phase 2 Summary](implementation/phase-2-windows-summary.md)
- [Phase 4: Repository Structure](implementation/phase-4-repository-structure.md)

### Validation reports

See the [validation index](validation/README.md) for environment, script, and phase validation records.

## How to read a report

Check its assessment date, source revision, scope, environment, and limitations before relying on a finding. A report that predates later code changes may be useful historical evidence but must be revalidated before it is treated as current.

For current implementation facts, use [Current Implementation Baseline](../architecture/current-state.md). For approved design decisions, use the [Architecture Decision Records](../architecture/decisions/).

## Adding a report

1. Put audits in \`audits/\`, implementation records in \`implementation/\`, and validation records in \`validation/\`.
2. Use a descriptive lowercase kebab-case filename for new reports.
3. Record the date, commit/revision, scope, evidence, results, limitations, and remediation status.
4. Link the report from the relevant index.
5. Do not label a report complete unless its exit criteria were actually checked.
