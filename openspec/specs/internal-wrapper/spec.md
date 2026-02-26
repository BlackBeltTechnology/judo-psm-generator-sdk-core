# internal-wrapper Specification

## Purpose
Generates internal dispatcher wrapper classes and operation exchange function classes that bridge between the SDK's external API and the internal dispatcher layer. Wrappers handle DTO-to-internal conversion and operation dispatch.

## Architecture
The module contains a single `@TemplateHelper` class (`InternalWrapperHelper`) and 2 Handlebars templates. It depends on `common`, `api`, and `impl` modules.

- **InternalWrapperHelper** — Provides wrapper-specific naming: `operationsDispatcherWrapperName` / `operationsDispatcherWrapperFqName` for wrapper classes, `operationsExchangeFunctionsName` / `operationsExchangeFunctionsFqName` for exchange function classes, and `allExchangeOperations(model)` for collecting all non-behaviour operations. Uses a configurable internal wrapper prefix via `StoredVariableHelper`.

Templates:
- `dto.dispatcher.wrapper.java` — Dispatcher wrapper class per transfer object type that has operations
- `operation.exchange.functions.java` — Exchange function class per transfer operation

## Requirements

### Requirement: Dispatcher wrappers SHALL be generated for types with operations
For each TransferObjectType that has operations (identified by `allOperationTransferObjectType`), a dispatcher wrapper class SHALL be generated.

#### Scenario: Wrapper for type with multiple operations
- **GIVEN** a TransferObjectType with bound and unbound operations
- **WHEN** the generator renders `dto.dispatcher.wrapper.java.hbs`
- **THEN** a wrapper class SHALL be generated that delegates each operation to the internal dispatcher

### Requirement: Exchange function classes SHALL be generated for all exchange operations
For each non-behaviour TransferOperation identified by `allExchangeOperations(model)`, an exchange function class SHALL be generated.

#### Scenario: Exchange function with input and output
- **GIVEN** a TransferOperation with both input parameter and return type
- **WHEN** the generator renders `operation.exchange.functions.java.hbs`
- **THEN** an exchange function class SHALL be generated handling DTO conversion for input and output

### Requirement: Wrapper code SHALL be provided by OperationHelper
The `wrapperImpl` and `exchangeFunctionImpl` methods in the api `OperationHelper` SHALL produce the implementation code used by the wrapper and exchange function templates.

#### Scenario: Wrapper implementation generation
- **GIVEN** a TransferOperation
- **WHEN** `OperationHelper.wrapperImpl(transferOperation)` is called
- **THEN** the wrapper implementation code SHALL be returned as a string
