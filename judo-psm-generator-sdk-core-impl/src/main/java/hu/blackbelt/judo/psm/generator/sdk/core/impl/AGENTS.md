# AGENTS.md — `judo-psm-generator-sdk-core-impl/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/impl`

Template helper for the implementation classes. It names the `*Impl` classes and their packages.

| File | Purpose |
| --- | --- |
| `JavaImplHelper.java` | `@TemplateHelper` class `JavaImplHelper`. `implPackageName` reads the thread-local key `implPrefix` and adds a trailing dot unless the prefix is empty. Provides `daoImplFqName`, `staticQueryNavigationImplFqName`, `initializerImplFqName` and related `*Impl` names. `relationTargetTypeEmptyReturnDefinition` returns `new java.util.ArrayList()`, `java.util.Optional.empty()` or `null`. |
