# operation Specification

## Purpose
Generates custom operation handler interfaces for transfer operations that have no predefined behaviour. These interfaces allow application developers to provide custom implementations for operations defined in the PSM model.

## Architecture
The module contains a single `@TemplateHelper` class (`OperationHelper` in the operation package) and 1 Handlebars template. It depends on `common`, `api`, and `impl` modules.

- **OperationHelper** — Provides operation-specific naming: `customOperationName` for the interface class, `transferOperationParentPath` / `transferOperationPackageName` / `transferOperationFqName` for package/path computation. Uses a configurable operation prefix via `StoredVariableHelper`.

Template:
- `operation.custom.java` — Custom operation interface with the operation's signature

## Requirements

### Requirement: Custom operation interfaces SHALL be generated for all customizable operations
For each TransferOperation identified by `allCustomizableOperations(model)` (operations without a specific behaviour), a custom operation interface SHALL be generated.

#### Scenario: Bound custom operation
- **GIVEN** a bound TransferOperation with input and output types and no predefined behaviour
- **WHEN** the generator renders `operation.custom.java.hbs`
- **THEN** an interface SHALL be generated with a method matching the operation signature

#### Scenario: Unbound custom operation
- **GIVEN** an unbound TransferOperation with no predefined behaviour
- **WHEN** the generator renders `operation.custom.java.hbs`
- **THEN** an interface SHALL be generated with the appropriate static operation signature

### Requirement: Operation interface naming SHALL follow convention
The generated interface class name SHALL be derived from `customOperationName(transferOperation)` and placed in the package from `transferOperationPackageName`.

#### Scenario: Operation naming
- **GIVEN** a TransferOperation named `approve` on type `OrderActions`
- **WHEN** `customOperationName` is called
- **THEN** a unique operation interface name SHALL be generated
