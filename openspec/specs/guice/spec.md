# guice Specification

## Purpose
Generates Google Guice dependency injection module wiring that binds DAO interfaces to their implementations. Produces a single Guice `Module` class per PSM model.

## Architecture
The module contains a single `@TemplateHelper` class (`GuiceHelper`) and 1 Handlebars template. It depends on `common`, `api`, and `impl` modules.

- **GuiceHelper** — Provides Guice-specific naming: `guiceDaoProviderModuleName` for the module class, `guiceProviderDaoMethodName` / `guiceProviderQueryNavigationMethodName` / `guiceProviderQueryDataMethodName` for provider method names. Uses a configurable Guice prefix via `StoredVariableHelper`.

Template:
- `guice-dao-provider.java` — Guice module class with provider bindings for all DAOs, static navigations, and static data accessors

## Requirements

### Requirement: A Guice module class SHALL be generated per model
A single `<ModelName>DaoProviderModule.java` class SHALL be generated containing provider bindings for all DAO types, static navigations, and static data accessors.

#### Scenario: Guice module generation
- **GIVEN** a PSM model named `Northwind` with DAO types and static navigations
- **WHEN** the generator renders `guice-dao-provider.java.hbs`
- **THEN** a Guice module class SHALL be generated with `@Provides` methods binding each DAO interface to its implementation

### Requirement: Provider method names SHALL follow naming convention
Each provider method SHALL be named using `guiceProviderDaoMethodName` which derives a unique method name from the transfer object type.

#### Scenario: DAO provider method
- **GIVEN** a DAO transfer object type named `OrderDao`
- **WHEN** `guiceProviderDaoMethodName` is called
- **THEN** the method name SHALL be derived from the type name following the Guice naming convention

### Requirement: Guice module SHALL bind static navigation and data accessors
The generated Guice module SHALL include provider methods for all static navigations and static data accessors in addition to DAO bindings.

#### Scenario: Static navigation binding
- **GIVEN** a PSM model with StaticNavigation elements
- **WHEN** the Guice module is generated
- **THEN** provider methods SHALL be included for each static navigation and static data accessor
