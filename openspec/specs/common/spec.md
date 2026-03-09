# common Specification

## Purpose
Provides shared Handlebars template fragments (`.hbs` partials) used by other generator modules. This module has no Java helpers of its own and defines no template entries in its `psm-sdk-core.yaml`.

## Architecture
The module contains `.hbs` partial templates in `src/main/resources/` that are referenced by templates in the api, impl, guice, spring, osgi, operation, internal-wrapper, and empty-custom-operation-osgi modules. All modules depend on common.

## Requirements

### Requirement: Shared partials SHALL be available to all generator modules
All `.hbs` partial templates in the common module SHALL be loadable by Handlebars when any other module's templates are rendered.

#### Scenario: Partial referenced by API template
- **GIVEN** an `.hbs` partial exists in the common module's resources
- **WHEN** the api module's `dao.java.hbs` template references the partial via `{{> partialName}}`
- **THEN** the partial SHALL be resolved and its content rendered inline

### Requirement: Common module SHALL define no template entries
The `psm-sdk-core.yaml` in the common module SHALL have an empty `templates` section, as it only provides partials for other modules.

#### Scenario: Empty template list
- **WHEN** the generator reads `common/src/main/resources/psm-sdk-core.yaml`
- **THEN** no template entries SHALL be registered from this module
