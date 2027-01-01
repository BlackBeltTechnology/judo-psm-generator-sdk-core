# AGENTS.md — `judo-psm-generator-sdk-core-common/src/main/resources`

Shared resources of the core SDK: the header partial that the templates include, and the template index.

| File | Purpose |
| --- | --- |
| `fragment.header.hbs` | Partial with the "G E N E R A T E D C L A S S" banner, included as `{{> fragment.header.hbs }}`. Prints `template.factoryExpression`, `template.pathExpression`, `template.name`, `template.templateName` always; `template.templateBaseUri` only when `isDebugPrint` is set. Many templates of the SDK core modules include it, so edits change their generated headers. |
| `psm-sdk-core.yaml` | Template index with one key, `templates:`, and no entries. The file has no content below the key. |
