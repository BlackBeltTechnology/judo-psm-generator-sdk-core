# AGENTS.md — `judo-psm-generator-sdk-core-guice/src/main/resources/guice`

Guice module template for DAOs, static navigations and static data.

| File | Purpose |
| --- | --- |
| `guice-dao-provider.java.hbs` | Template of `{{ guiceDaoProviderModuleName self }}`, an `AbstractModule` with an empty `configure`. Per DAO, static navigation and static data it emits a `@Provides` method that creates the `*Impl` class and calls `setDao`, `setAsmModel` and `setPayloadValidator`. The header is `package {{ guicePackageName }};`, so an empty prefix produces `package ;`, which does not compile. |
