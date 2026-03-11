# Contributing to JUDO PSM Generator SDK Core

## Development Environment Setup

Your development environment must meet these requirements:

- **Java 21** JDK
- **Maven 3.9.4+** (or use the included `./mvnw` wrapper)
- See the [parent project's contributing guide](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc) for additional environment details

## Code Structure

This project is a multi-module Maven reactor that generates SDK core Java classes from PSM models. Each module contributes Handlebars templates (`.hbs`) and helper classes (`*Helper.java`) that work together during code generation.

```mermaid
flowchart TD
    subgraph "Template Modules"
        common["common — shared templates"]
        api["api — DAO/DTO interfaces"]
        impl["impl — DAO implementations"]
        guice["guice — Guice wiring"]
        spring["spring — Spring config"]
        osgi["osgi — OSGi descriptors"]
        operation["operation — handlers"]
        wrapper["internal-wrapper"]
        emptyOp["empty-custom-operation-osgi"]
    end
    subgraph "Testing"
        test["test — 28+ PSM model\nintegration tests"]
    end
    test -.->|generates & compiles| api
    test -.->|generates & compiles| impl
```

Each module follows the same internal structure:

| Directory | Contents |
|-----------|----------|
| `src/main/java/…/*Helper.java` | Template helper class with `@TemplateHelper` annotation |
| `src/main/resources/psm-sdk-core.yaml` | Template entry declarations (factory/path/template mappings) |
| `src/main/resources/**/*.hbs` | Handlebars template files |

## Build & Test Commands

```bash
# Full build
mvn clean install

# Run tests only
mvn clean test

# Run tests for a specific module
mvn clean test -pl judo-psm-generator-sdk-core-test

# Build a single module with dependencies
mvn clean install -pl judo-psm-generator-sdk-core-api -am
```

## Submitting an Issue

Before filing a new issue, search the [issue tracker](https://github.com/BlackBeltTechnology/judo-psm-generator-sdk-core/issues) — your problem may already be resolved or discussed.

When reporting a bug, include:

- Output of `java -version` and `mvn -version`
- Relevant `pom.xml` or `.flattened-pom.xml`
- A minimal reproduction case that demonstrates the failure

A minimal reproduction helps maintainers confirm and fix bugs quickly. File new issues via the [issue form](https://github.com/BlackBeltTechnology/judo-psm-generator-sdk-core/issues/new/choose).

## Submitting a Pull Request

This project follows [GitHub's standard forking model](https://guides.github.com/activities/forking/). Fork the repository, create a feature branch, and submit a pull request.

> **Important:** Every commit must reference a JIRA ticket number (e.g., `JNG-xxx`). Commits without ticket numbers will not be accepted.
