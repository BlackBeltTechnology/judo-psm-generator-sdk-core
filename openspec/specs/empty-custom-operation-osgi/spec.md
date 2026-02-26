# empty-custom-operation-osgi Specification

## Purpose
Generates empty/stub OSGi implementations for custom operations, providing no-op implementations that satisfy OSGi service requirements while allowing developers to replace them with real implementations.

## Architecture
The module contains a single `@TemplateHelper` class (`JavaEmptyCustomOperationOsgiHelper`) and 1 Handlebars template. It depends on `common`, `api`, `impl`, and `internal-wrapper` modules.

- **JavaEmptyCustomOperationOsgiHelper** — Provides naming for empty custom operation OSGi components: `emptyCustomOperationOsgiName` / `emptyCustomOperationOsgiFqName` for the component class, and path/package computation methods. Uses a configurable empty custom operation OSGi prefix.

Template:
- `empty-custom-operation-implementation-osgi.java` — Empty custom operation OSGi component per customizable operation

## Requirements

### Requirement: Empty operation implementations SHALL be generated for all custom operations
For each customizable operation identified by `allCustomOperations(model)`, an empty OSGi component implementation SHALL be generated.

#### Scenario: Empty operation stub generation
- **GIVEN** a TransferOperation without a predefined behaviour
- **WHEN** the generator renders `empty-custom-operation-implementation-osgi.java.hbs`
- **THEN** an OSGi component class SHALL be created implementing the custom operation interface with a no-op body

### Requirement: Empty implementations SHALL be replaceable
The generated empty implementations SHALL be designed so that real custom operation implementations can replace them in the OSGi service registry.

#### Scenario: Service replacement
- **GIVEN** an empty custom operation OSGi component registered as a service
- **WHEN** a real implementation component is registered with higher service ranking
- **THEN** the real implementation SHALL take precedence over the empty stub

### Requirement: Empty operation components SHALL follow the OSGi naming convention
Generated component class names SHALL be derived from `emptyCustomOperationOsgiName(transferOperation)` and placed in the package from `emptyCustomOperationOsgiPackageName`.

#### Scenario: Component naming
- **GIVEN** a TransferOperation
- **WHEN** `emptyCustomOperationOsgiName` is called
- **THEN** a unique OSGi component name SHALL be generated using the configured prefix
