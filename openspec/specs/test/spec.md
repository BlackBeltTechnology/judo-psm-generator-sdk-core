# test Specification

## Purpose
Integration test module that validates the entire code generation pipeline by generating SDK core code from 28+ PSM test models and compiling the output. A successful compilation proves that all templates produce valid, consistent Java source code.

## Architecture
The module depends on all other modules and uses the `judo-psm-generator-maven-plugin` to run code generation during the test phase. Each PSM model is configured as a separate plugin execution generating into a distinct output directory under `target/`. The build-helper-maven-plugin adds each output directory as a test source root so that the Java compiler verifies the generated code.

Test models include: Northwind, SalesModel, QueryModel, NavigationTest, FunctionsExternals, RelationTest, OperationParametersTest, abstract models for inheritance testing, and others.

Additional test dependencies beyond the parent: Spring Beans/Context, OSGi core/annotations/cmpn, Google Guice — ensuring generated code compiles against all DI/runtime frameworks.

## Requirements

### Requirement: Generated code SHALL compile for all test models
For each configured PSM test model, the generator SHALL produce Java source code that compiles without errors.

#### Scenario: Northwind model generation and compilation
- **GIVEN** the Northwind PSM test model
- **WHEN** `mvn clean test -pl judo-psm-generator-sdk-core-test` is executed
- **THEN** the generated Java source code SHALL compile successfully

#### Scenario: Model with abstract types
- **GIVEN** a PSM test model containing abstract transfer object types
- **WHEN** code generation runs
- **THEN** the generated DAO, DTO, and implementation classes SHALL compile correctly with proper abstract type handling

### Requirement: All generator modules SHALL contribute to test generation
The test module SHALL depend on all generator modules (api, impl, guice, spring, osgi, operation, internal-wrapper, empty-custom-operation-osgi) to ensure complete SDK generation is tested.

#### Scenario: Complete module coverage
- **GIVEN** the test module's POM dependencies
- **WHEN** the generator runs with all modules on the classpath
- **THEN** templates from all modules SHALL contribute to the generated output

### Requirement: Test models SHALL cover diverse PSM patterns
The test suite SHALL include models covering various PSM patterns: mapped/unmapped types, single/multi relations, static navigations, operations with parameters and faults, enumerations, and initializers.

#### Scenario: Relation variety coverage
- **GIVEN** the RelationTest PSM model
- **WHEN** code generation runs
- **THEN** the generated code SHALL handle single relations, multi relations, containment, derived relations, and transient relations correctly
