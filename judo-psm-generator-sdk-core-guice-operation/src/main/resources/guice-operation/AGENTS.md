# AGENTS.md — `judo-psm-generator-sdk-core-guice-operation/src/main/resources/guice-operation`

Guice module for operations (no OSGi).

| File | Purpose |
| --- | --- |
| `guice-operation-provider.java.hbs` | Template of `{{ guiceOperationProviderModuleName self }}`, an `AbstractModule`. `configure` creates a `MapBinder` from `String` to `Optional` of `Function` of `Payload`, and an `OptionalBinder` per `allExchangeOperations`. It emits `@Provides` methods for initializers and dispatchers, `@ProvidesIntoMap` for exchange functions. Exchange functions exist only when the `Optional` operation is present. |
