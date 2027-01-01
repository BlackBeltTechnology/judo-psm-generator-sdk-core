# AGENTS.md — `judo-psm-generator-sdk-core-operation/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/operation`

Java package of the operation template helpers. `OperationHelper` is a `@TemplateHelper` used by the operation templates in `src/main/resources/operation`.

| File | Purpose |
| --- | --- |
| `OperationHelper.java` | `@TemplateHelper` with a `resolve` override for `container` and `hasParam` on `TransferOperation` contexts. Static helpers: `operationPackageName()`, `transferOperationFqName(...)`, `customOperationName(...)`. `operationPackageName()` calls `.equals("")` on the `operationPrefix` thread-local, so an unset value fails there. |
