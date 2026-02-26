# osgi Specification

## Purpose
Generates OSGi Declarative Services component descriptors that register DAOs, query customizers, initializers, dispatcher wrappers, exchange functions, and operation capabilities as OSGi services.

## Architecture
The module contains a single `@TemplateHelper` class (`JavaOsgiHelper`) and 7 Handlebars templates. It depends on `common`, `api`, `impl`, and `internal-wrapper` modules.

- **JavaOsgiHelper** — Provides OSGi-specific naming for all component types: DAOs (`daoOsgiName`), query customizers (`queryCustomizerOsgiName`, `relationQueryCustomizerOsgiName`, `staticQueryNavigationQueryCustomizerOsgiName`), static navigations/data (`staticQueryNavigationOsgiName`, `staticQueryDataOsgiName`), initializers (`initializerOsgiName`), dispatcher wrappers (`operationsDispatcherWrapperOsgiName`), exchange functions (`operationsExchangeFunctionsOsgiName`), and operation capabilities (`operationsCapabilityOsgiName`). Uses a configurable OSGi prefix.

Templates:
- `osgi-dao-component.java` — OSGi DAO component per DAO type
- `osgi-query-static-navigation-interface-component.java` — Static navigation OSGi component
- `osgi-query-static-data-interface-component.java` — Static data OSGi component
- `osgi-initializer-component.java` — Initializer OSGi component
- `osgi-dispatcher-wrapper-component.java` — Dispatcher wrapper OSGi component
- `osgi-exchange-functions-component.java` — Exchange functions OSGi component
- `osgi-operation-capability.java` — Operation capability OSGi component

## Requirements

### Requirement: OSGi DAO components SHALL be generated for all DAO types
For each DAO transfer object type, an OSGi Declarative Services component class SHALL be generated.

#### Scenario: DAO OSGi component
- **GIVEN** a DAO transfer object type
- **WHEN** the generator renders `osgi-dao-component.java.hbs`
- **THEN** an OSGi component class SHALL be created with `@Component` annotation registering the DAO implementation as a service

### Requirement: OSGi static query components SHALL be generated
For each static navigation and static data element, OSGi component classes SHALL be generated.

#### Scenario: Static navigation OSGi component
- **GIVEN** a StaticNavigation element
- **WHEN** the generator processes `osgi-query-static-navigation-interface-component.java.hbs`
- **THEN** an OSGi component SHALL be created registering the static navigation implementation

### Requirement: OSGi initializer components SHALL be generated
For each initializer type, an OSGi component class SHALL be generated.

#### Scenario: Initializer OSGi component
- **GIVEN** a TransferObjectType classified as an initializer
- **WHEN** the generator renders `osgi-initializer-component.java.hbs`
- **THEN** an OSGi component SHALL be created registering the initializer implementation

### Requirement: OSGi dispatcher wrapper and exchange function components SHALL be generated
For types with operations, OSGi components SHALL be generated for dispatcher wrappers and exchange functions.

#### Scenario: Dispatcher wrapper OSGi component
- **GIVEN** a TransferObjectType with operations
- **WHEN** the generator processes `osgi-dispatcher-wrapper-component.java.hbs`
- **THEN** an OSGi component SHALL be created for the dispatcher wrapper

### Requirement: OSGi operation capability components SHALL be generated
For each custom operation, an OSGi capability component SHALL be generated.

#### Scenario: Operation capability
- **GIVEN** a customizable TransferOperation
- **WHEN** the generator renders `osgi-operation-capability.java.hbs`
- **THEN** an OSGi capability component SHALL be created
