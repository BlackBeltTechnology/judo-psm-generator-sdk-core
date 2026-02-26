# api Specification

## Purpose
Generates the API layer of the SDK core: DAO interfaces, DTO classes, builders, identifiers, masks, enumerations, query customizers, static query accessors, initializers, and exception types from PSM model elements.

## Architecture
The module contains 10 `@TemplateHelper` classes extending `StaticMethodValueResolver` and 19 Handlebars templates declared in `psm-sdk-core.yaml`. Key classes:

- **ModelHelper** — Model traversal and element collection/filtering (e.g., `allTransferObjectType`, `allEnumType`, `allStaticNavigation`)
- **JavaApiHelper** — Naming conventions for DAOs, DTOs, builders, identifiers, masks, enums, query customizers, and static queries
- **JavaNamespaceHelper** — Java package path computation with keyword escaping
- **ObjectTypeHelper** — Transfer object type classification (isDao, isMapped, isFaultType, isInitializer) and relation/attribute enumeration
- **AttributeHelper** — Attribute type analysis (filter types, derived attributes, parametrized attributes)
- **RelationHelper** — Relation semantics (isCreateAllowed, isContainment, isDerived, isTransient)
- **OperationHelper** — Operation metadata, method signatures, throws clauses
- **StaticNavigationHelper** / **StaticDataHelper** — Static query parameter and target type resolution
- **StoredVariableHelper** — Thread-local context storage for template parameters (apiPrefix, identifierType, generateOptionalTypes)

## Requirements

### Requirement: DAO interfaces SHALL be generated for all DAO transfer object types
For each transfer object type identified by `allDaoTransferObjectType(model)`, a DAO interface SHALL be generated.

#### Scenario: DAO generation for mapped transfer object
- **GIVEN** a PSM model containing a mapped TransferObjectType that qualifies as a DAO (not actor, not parameter object, not query customizer, not metadata)
- **WHEN** the generator processes the api module templates
- **THEN** a `<ClassName>Dao.java` interface file SHALL be created at the API package path

### Requirement: DTO classes SHALL be generated for all transfer object types
For each transfer object type identified by `allTransferObjectType(model)`, a DTO class SHALL be generated.

#### Scenario: DTO with attributes and relations
- **GIVEN** a TransferObjectType with attributes and relations
- **WHEN** the generator renders `dto.java.hbs`
- **THEN** the generated DTO SHALL contain typed getter/setter methods for all attributes and relations

### Requirement: Builder classes SHALL be generated for all transfer object types
For each transfer object type, a corresponding builder class SHALL be generated following the fluent builder pattern.

#### Scenario: Builder generation
- **GIVEN** a TransferObjectType named `Order`
- **WHEN** the generator renders `dto.builder.java.hbs`
- **THEN** an `OrderBuilder.java` class SHALL be created with fluent setter methods

### Requirement: Query customizers SHALL be generated for DAO types and relations
Query customizer classes SHALL be generated per DAO type and per collection relation.

#### Scenario: Relation query customizer
- **GIVEN** a TransferObjectRelation that is a collection relation on a DAO type
- **WHEN** the generator processes `querycustomizer.relation.java.hbs`
- **THEN** a relation-specific query customizer class SHALL be generated

### Requirement: Enum types SHALL be generated for all PSM enumerations
For each EnumerationType in the model, a Java enum SHALL be generated.

#### Scenario: Enum generation
- **GIVEN** a PSM EnumerationType with members
- **WHEN** the generator renders `enum.java.hbs`
- **THEN** a Java enum SHALL be created with a constant for each enumeration member

### Requirement: Static navigation accessors SHALL be generated
For each StaticNavigation element, an accessor class and query customizer SHALL be generated.

#### Scenario: Parametrized static navigation
- **GIVEN** a StaticNavigation with a parametrized getter expression
- **WHEN** the generator renders `static.query.navigation.java.hbs`
- **THEN** the accessor class SHALL accept the parameter type and return the target type

### Requirement: Exception types SHALL be generated for fault transfer object types
For each fault type identified by `allFaultTransferObjectType(model)`, an exception class SHALL be generated.

#### Scenario: Fault type exception
- **GIVEN** a TransferObjectType classified as a fault type
- **WHEN** the generator renders `dao.fault.java.hbs`
- **THEN** a `<ClassName>Exception.java` class SHALL be created extending the appropriate exception base

### Requirement: Java reserved keywords SHALL be escaped in generated names
The `safeName` method in `JavaNamespaceHelper` SHALL append an underscore to any Java reserved keyword used as a name.

#### Scenario: Reserved keyword in element name
- **GIVEN** a NamedElement with the name `class`
- **WHEN** the helper generates a Java identifier
- **THEN** the result SHALL be `class_`

### Requirement: Initializer classes SHALL be generated for initializer types
For each transfer object type that qualifies as an initializer, an initializer interface SHALL be generated.

#### Scenario: Initializer interface
- **GIVEN** a TransferObjectType where `isInitializer` returns true
- **WHEN** the generator processes `initializer.java.hbs`
- **THEN** a `<ClassName>Initializer.java` interface SHALL be created
