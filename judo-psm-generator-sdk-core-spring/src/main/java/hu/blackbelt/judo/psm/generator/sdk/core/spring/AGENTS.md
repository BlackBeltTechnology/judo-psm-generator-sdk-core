# AGENTS.md — `judo-psm-generator-sdk-core-spring/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/spring`

Java package of the Spring template helper. `SpringHelper` gives the package and class names used by the templates in `src/main/resources/spring`.

| File | Purpose |
| --- | --- |
| `SpringHelper.java` | `@TemplateHelper` with Spring names: `springPath()`, `springPackageName()`, `springDaoProviderModuleName(Model)`, `springDaoProviderModuleImplName(Model)`, `springProviderDaoMethodName(...)`. `springPackageName()` returns the prefix with no trailing dot, but `springDaoProviderModuleImplName` prepends `springPackageName() + "."`, so an empty prefix yields a name starting with a dot. |
