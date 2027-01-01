# AGENTS.md — `judo-psm-generator-sdk-core-osgi/src/main/resources/osgi`

Handlebars templates for OSGi declarative-services components. Each component wraps one generated implementation class, registers it as a service and rebinds its references.

| File | Purpose |
| --- | --- |
| `osgi-dao-component.java.hbs` | Template for `{{ daoOsgiName self }}`. Activates `{{ daoImplFqName self }}` and registers it under `{{ daoFqName self }}`. `unsetAsmModel` only nulls the field and does not clear `impl`, unlike `unsetDao`. `deactivate` swallows all exceptions. |
| `osgi-dispatcher-wrapper-component.java.hbs` | Template for `{{ operationsDispatcherWrapperOsgiName self }}`. Registers `{{ operationsDispatcherWrapperFqName self }}` as the `{{ operationClassFqName self }}` service. `Dispatcher` is bound with `setDispatcher` and cleared with `unsetDispatcher`, which calls `bindDispatcher(null)`. |
| `osgi-exchange-functions-component.java.hbs` | Template for `{{ operationsExchangeFunctionsOsgiName self }}`, registered as `java.util.function.Function`. Properties: `judo.model.name`, `operation.name` (`operationAsmFqName self`) and `script=false`. Binds the `{{ transferOperationFqName self }}` reference through `setOperation`. |
| `osgi-initializer-component.java.hbs` | Template for `{{ initializerOsgiName self }}`, registering `{{ initializerImplFqName self }}` under `{{ initializerClassFqName self }}`. Same DAO, AsmModel and PayloadValidator wiring as the DAO component; `unsetAsmModel` only nulls the field. |
| `osgi-operation-capability.java.hbs` | Template for `{{ operationsCapabilityOsgiName self }}`, an empty class with only a `Capability` annotation whose `objectClass` is `{{ transferOperationFqName self }}`. The class body is empty. |
| `osgi-query-static-data-interface-component.java.hbs` | Template for `{{ staticQueryDataOsgiName self }}`, registering `{{ staticQueryDataImplFqName self }}` under `{{ staticQueryDataFqName self }}`. Same wiring as the DAO component; `unsetAsmModel` only nulls the field. |
| `osgi-query-static-navigation-interface-component.java.hbs` | Template for `{{ staticQueryNavigationOsgiName self }}`, registering `{{ staticQueryNavigationImplFqName self }}`. Same wiring as the DAO component; in `unsetAsmModel` the `impl.setAsmModel(null)` call is commented out. |
