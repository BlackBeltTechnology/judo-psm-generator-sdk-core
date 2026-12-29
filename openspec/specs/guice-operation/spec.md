# guice-operation Specification

## Purpose
Generates a Guice module that wires the initializers and operations of a model without OSGi. See JNG-6510.

## Requirements

### Requirement: Operations SHALL be wired without OSGi
A class `<ModelName>OperationModules` SHALL be generated per model in the package of the template parameter `guicePrefix`. It SHALL provide the initializers, the operation callers and a map of the operation functions by operation name. The build SHALL also list the generators `guice`, `operation` and `internal-wrapper`.

#### Scenario: Operation without a Java implementation
- **GIVEN** an operation that has a script and no bound Java implementation
- **WHEN** the map of the operation functions is injected
- **THEN** the entry of the operation SHALL be an empty `Optional`

#### Scenario: Build that only needs the DAO module
- **GIVEN** a build that lists `judo-psm-generator-sdk-core-guice` but not `judo-psm-generator-sdk-core-guice-operation`
- **WHEN** the generator runs
- **THEN** only the DAO module SHALL be generated

#### Scenario: Model without operations
- **GIVEN** a model that has no custom operation
- **WHEN** the map of the operation functions is injected
- **THEN** it SHALL be empty
