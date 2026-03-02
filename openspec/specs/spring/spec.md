# spring Specification

## Purpose
Generates Spring Framework auto-configuration classes that register DAO implementations as Spring beans. Produces a configuration class, `spring.factories`, and `AutoConfiguration.imports` files.

## Architecture
The module contains a single `@TemplateHelper` class (`SpringHelper`) and 3 Handlebars templates. It depends on `common`, `api`, and `impl` modules.

- **SpringHelper** — Provides Spring-specific naming: `springDaoProviderModuleName` / `springDaoProviderModuleImplName` for the config class, `springProviderDaoMethodName` / `springProviderQueryNavigationMethodName` / `springProviderQueryDataMethodName` for bean method names. Uses a configurable Spring prefix via `StoredVariableHelper`.

Templates:
- `spring-dao-provider.java` — Spring `@Configuration` class with `@Bean` methods for all DAOs
- `spring.factories` — META-INF `spring.factories` for Spring Boot auto-configuration
- `AutoConfiguration.imports` — Spring Boot 3.x auto-configuration import file

## Requirements

### Requirement: A Spring configuration class SHALL be generated per model
A single `@Configuration` class SHALL be generated containing `@Bean` methods for all DAO implementations, static navigations, and static data accessors.

#### Scenario: Spring config generation
- **GIVEN** a PSM model with DAO types
- **WHEN** the generator renders `spring-dao-provider.java.hbs`
- **THEN** a `@Configuration` class SHALL be generated with `@Bean` methods for each DAO

### Requirement: Spring Boot auto-configuration files SHALL be generated
Both `spring.factories` and `AutoConfiguration.imports` files SHALL be generated to enable automatic bean registration.

#### Scenario: spring.factories generation
- **GIVEN** a PSM model
- **WHEN** the generator renders `spring.factories.hbs`
- **THEN** a `META-INF/spring.factories` file SHALL be generated referencing the configuration class

#### Scenario: AutoConfiguration.imports generation
- **GIVEN** a PSM model
- **WHEN** the generator renders `AutoConfiguration.imports.hbs`
- **THEN** a `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` file SHALL be generated

### Requirement: Bean method names SHALL follow naming convention
Each `@Bean` method SHALL be uniquely named using `springProviderDaoMethodName` derived from the transfer object type.

#### Scenario: DAO bean method
- **GIVEN** a DAO transfer object type
- **WHEN** `springProviderDaoMethodName` is called
- **THEN** a unique bean method name SHALL be generated following Spring naming conventions
