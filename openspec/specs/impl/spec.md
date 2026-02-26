# impl Specification

## Purpose
Generates the implementation layer of the SDK core: concrete DAO implementations, query customizer implementations, static navigation/data implementations, and initializer implementations.

## Architecture
The module contains a single `@TemplateHelper` class (`JavaImplHelper`) and 7 Handlebars templates declared in `psm-sdk-core.yaml`. It depends on both `common` and `api` modules.

- **JavaImplHelper** — Provides implementation-layer naming: `daoImplName`, `queryCustomizerImplName`, `staticQueryNavigationImplName`, `initializerImplName`, and path/package computation for the impl layer. Uses a configurable impl prefix via `StoredVariableHelper`.

Templates:
- `dao.implementation.java` — DAO implementation classes
- `querycustomizer.implementation.java` — Query customizer implementations
- `querycustomizer.relation.implementation.java` — Relation-specific query customizer implementations
- `static.query.navigation.implementation.java` — Static navigation DAO implementations
- `static.query.data.implementation.java` — Static data DAO implementations
- `querycustomizer.static.query.navigation.implementation.java` — Static navigation query customizer implementations
- `initializer.implementation.java` — Initializer implementations

## Requirements

### Requirement: DAO implementations SHALL be generated for all DAO transfer object types
For each DAO type, a concrete implementation class SHALL be generated that implements the corresponding API DAO interface.

#### Scenario: DAO implementation with relations
- **GIVEN** a DAO transfer object type with single and multi relations
- **WHEN** the generator renders `dao.implementation.java.hbs`
- **THEN** the implementation SHALL provide method bodies for all DAO interface methods including relation-specific CRUD operations

### Requirement: Implementation classes SHALL use the impl package prefix
All generated implementation classes SHALL be placed in the package determined by `namedElementImplPackageName`, which uses the configurable impl prefix.

#### Scenario: Impl package naming
- **GIVEN** an impl prefix of `__default` and a NamedElement in namespace `demo::services`
- **WHEN** `namedElementImplPackageName` is called
- **THEN** the package SHALL be `__default.demo.services`

### Requirement: Query customizer implementations SHALL be generated for DAO types and relations
For each DAO type and each relation with a query customizer, concrete implementation classes SHALL be generated.

#### Scenario: Relation query customizer implementation
- **GIVEN** a collection relation on a DAO type
- **WHEN** the generator processes `querycustomizer.relation.implementation.java.hbs`
- **THEN** an implementation class SHALL be generated that implements the relation query customizer API interface

### Requirement: Initializer implementations SHALL be generated for initializer types
For each initializer transfer object type, an implementation class SHALL be generated.

#### Scenario: Initializer implementation
- **GIVEN** a TransferObjectType classified as an initializer
- **WHEN** the generator renders `initializer.implementation.java.hbs`
- **THEN** an implementation class SHALL be created implementing the initializer API interface

### Requirement: Empty return values SHALL match relation cardinality
The `relationTargetTypeEmptyReturnDefinition` method SHALL return `null` for single relations, `new ArrayList<>()` for collection relations, and `Optional.empty()` for optional relations.

#### Scenario: Collection relation empty return
- **GIVEN** a collection TransferObjectRelation
- **WHEN** `relationTargetTypeEmptyReturnDefinition` is called
- **THEN** the result SHALL be `new java.util.ArrayList<>()`
