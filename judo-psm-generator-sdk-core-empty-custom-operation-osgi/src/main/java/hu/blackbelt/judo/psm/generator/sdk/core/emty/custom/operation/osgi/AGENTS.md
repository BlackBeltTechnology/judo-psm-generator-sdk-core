# AGENTS.md — `judo-psm-generator-sdk-core-empty-custom-operation-osgi/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/emty/custom/operation/osgi`

Template helper for the OSGi stub classes of custom operations. The package path keeps the misspelled `emty` segment.

| File | Purpose |
| --- | --- |
| `JavaEmptyCustomOperationOsgiHelper.java` | `@TemplateHelper` class `JavaEmptyCustomOperationOsgiHelper`. Gives names for a `TransferOperation` stub: `emptyCustomOperationOsgiName` (suffix `CustomImplementation`), `emptyCustomOperationOsgiPackageName`, `emptyCustomOperationOsgiFqName`. Prefix comes from the thread-local key `emptyCustomOperationOsgiPrefix`; empty prefix gives no base package. |
