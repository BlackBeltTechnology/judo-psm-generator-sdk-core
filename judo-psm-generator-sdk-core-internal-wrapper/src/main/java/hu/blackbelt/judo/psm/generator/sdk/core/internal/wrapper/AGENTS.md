# AGENTS.md — `judo-psm-generator-sdk-core-internal-wrapper/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/internal/wrapper`

Java package of the internal-wrapper template helpers. Helpers are `@TemplateHelper` classes whose static methods are called from the Handlebars templates in `src/main/resources/internal`.

| File | Purpose |
| --- | --- |
| `InternalWrapperHelper.java` | `@TemplateHelper` static helpers: `internalWrapperPackageName()`, `operationsDispatcherWrapperFqName(...)`, `operationsExchangeFunctionsFqName(...)`, `allExchangeOperations(Model)`. `internalWrapperPackageName()` calls `.equals("")` on the `internalWrapperPrefix` thread-local, so an unset value fails there. Header says `JUDO PSM Generator SDK Core Spring`. |
