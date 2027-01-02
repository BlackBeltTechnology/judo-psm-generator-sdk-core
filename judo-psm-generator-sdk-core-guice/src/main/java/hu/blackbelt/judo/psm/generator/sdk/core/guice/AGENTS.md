# AGENTS.md — `judo-psm-generator-sdk-core-guice/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/guice`

Template helper for the Guice DAO module. It gives the package path and the provider method names.

| File | Purpose |
| --- | --- |
| `GuiceHelper.java` | `@TemplateHelper` class `GuiceHelper`. `guicePath` and `guicePackageName` read the thread-local key `guicePrefix`; `guicePackageName` returns the prefix unchanged, so an empty prefix gives an empty name. `guiceDaoProviderModuleName` returns `<Model>DaoModules`; the provider method names start with `provide__`. |
