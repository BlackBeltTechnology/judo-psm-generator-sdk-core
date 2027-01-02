# AGENTS.md — `judo-psm-generator-sdk-core-guice-operation/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/guice/operation`

Template helper for the Guice operation module. It names the provider methods of operations and exchange functions.

| File | Purpose |
| --- | --- |
| `GuiceOperationHelper.java` | `@TemplateHelper` class `GuiceOperationHelper`. `guiceOperationProviderModuleName(Model)` returns `<Model>OperationModules`. `guiceProviderInitializerMethodName`, `guiceProviderOperationsMethodName` and `guiceProviderExchangeFunctionsMethodName` return `provide__` plus the FQ class name with dots replaced by `__`. Private `methodName` does the replacement. |
