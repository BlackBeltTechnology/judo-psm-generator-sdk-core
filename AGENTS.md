# JUDO PSM Generator SDK Core - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-psm-generator-sdk-core
**License:** Eclipse Public License 2.0 (EPL-2.0) OR GPL-2.0 WITH Classpath-exception-2.0
**Java Version:** 21
**Build System:** Maven 3.9.4 with Maven Wrapper (`./mvnw`)

1. Handlebars-based code generator that transforms PSM (Platform-Specific Model) definitions into Java SDK core classes
2. Generates DAOs, DTOs, builders, enumerations, query customizers, static navigation accessors, operation handlers, initializers, and exception types
3. Produces dependency injection wiring for Guice, Spring, and OSGi from the same PSM model
4. Uses `@TemplateHelper`-annotated Java helper classes that expose static methods to Handlebars templates via SpEL expressions
5. Each module contributes templates declared in `psm-sdk-core.yaml` configurations, with factory expressions selecting model elements and path expressions computing output file paths

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-psm-generator-sdk-core/
├── pom.xml                                          # Parent reactor POM
├── judo-psm-generator-sdk-core-common/              # Shared Handlebars templates
├── judo-psm-generator-sdk-core-api/                 # API layer: DAOs, DTOs, builders, enums, queries
├── judo-psm-generator-sdk-core-impl/                # Implementation layer: DAO impls, query impls
├── judo-psm-generator-sdk-core-guice/               # Guice DI module wiring
├── judo-psm-generator-sdk-core-spring/              # Spring auto-configuration
├── judo-psm-generator-sdk-core-operation/            # Custom operation handlers
├── judo-psm-generator-sdk-core-internal-wrapper/     # Internal dispatcher wrappers
├── judo-psm-generator-sdk-core-osgi/                # OSGi component descriptors
├── judo-psm-generator-sdk-core-empty-custom-operation-osgi/  # Empty operation stubs
├── judo-psm-generator-sdk-core-test/                # Integration tests (28+ PSM models)
├── .github/workflows/                               # CI/CD (11 workflow files)
└── logback-test.xml                                 # Test logging configuration
```

## Core Modules

### Template & Helper Modules

| Module | Type | Purpose | Key Helper | Templates |
|--------|------|---------|------------|-----------|
| `common/` | Library | Shared Handlebars template fragments | — | Shared `.hbs` partials |
| `api/` | Generator | API interfaces: DAOs, DTOs, builders, masks, enums, query customizers, static queries, identifiers, initializers | `ModelHelper`, `JavaApiHelper`, `JavaNamespaceHelper`, `ObjectTypeHelper`, `AttributeHelper`, `RelationHelper`, `OperationHelper`, `StaticNavigationHelper`, `StaticDataHelper`, `StoredVariableHelper` | 19 templates |
| `impl/` | Generator | DAO implementations, query customizer impls, initializer impls | `JavaImplHelper` | 7 templates |
| `operation/` | Generator | Custom operation handler interfaces | `OperationHelper` | 1 template |
| `internal-wrapper/` | Generator | Dispatcher wrapper classes and operation exchange functions | `InternalWrapperHelper` | 2 templates |

### DI & Runtime Wiring Modules

| Module | Type | Purpose | Key Helper | Templates |
|--------|------|---------|------------|-----------|
| `guice/` | Generator | Guice `Provider` bindings for DAO implementations | `GuiceHelper` | 1 template |
| `spring/` | Generator | Spring `@Configuration` classes, `spring.factories`, and `AutoConfiguration.imports` | `SpringHelper` | 3 templates |
| `osgi/` | Generator | OSGi Declarative Services component descriptors | `JavaOsgiHelper` | 7 templates |
| `empty-custom-operation-osgi/` | Generator | Empty/stub custom operation OSGi implementations | `JavaEmptyCustomOperationOsgiHelper` | 1 template |

### Testing

| Module | Type | Purpose |
|--------|------|---------|
| `test/` | Integration Test | Generates code from 28+ PSM test models (Northwind, SalesModel, QueryModel, etc.), compiles all output to validate correctness |

## Technology Stack

### Core Technologies
- **Handlebars** (jknack 4.1.2) — Template engine for Java source generation
- **Spring Expression Language** (SpEL 5.0.0) — Used in factory and path expressions within `psm-sdk-core.yaml`
- **judo-meta-psm** — EMF-based Platform-Specific Model metamodel
- **judo-generator-commons** — Base generator framework providing `StaticMethodValueResolver` and `@TemplateHelper` annotation
- **judo-dao-api** / **judo-sdk-common** / **judo-dispatcher-api** — Runtime API contracts that generated code implements
- **Lombok** (1.18.34) — Annotation processing for helper classes (provided scope)
- **Google Guava** (30.0-jre) — Utility collections and helpers

### Build & Quality
- **Maven 3.9.4** with Maven Wrapper (`./mvnw`)
- **Maven Bundle Plugin** (Felix 5.1.2) — All modules produce OSGi bundles
- **Flatten Maven Plugin** — CI-friendly `${revision}` versioning
- **JaCoCo** (0.8.12) — Code coverage
- **SonarQube** — Static analysis (on `develop` branch)
- **Surefire** (3.5.1) — Test execution with Java 21 module opens

## Build Commands

```bash
# Full build (all modules)
mvn clean install

# Run tests only
mvn clean test

# Build skipping tests
mvn clean install -DskipTests

# Build a single module with dependencies
mvn clean install -pl judo-psm-generator-sdk-core-api -am

# Run tests for the test module only
mvn clean test -pl judo-psm-generator-sdk-core-test

# Skip all modules (parent POM only)
mvn clean install -DskipModules=true

# Release build with signing
./mvnw -B -Drevision=$VERSION -Psign-artifacts -Prelease-judong deploy
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default; includes all child modules (skip with `-DskipModules=true`) |
| `sign-artifacts` | GPG-signs artifacts for release |
| `release-dummy` | Deploys to local `/tmp/` directory for testing |
| `release-judong` | Deploys snapshots to `nexus.judo.technology` |
| `release-central` | Deploys to Maven Central via OSSRH with staging |
| `generate-github-asciidoc-diagrams` | Generates PNG diagrams from AsciiDoc sources |
| `update-source-code-license` | Updates EPL-2.0 license headers in source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent reactor POM: all shared dependencies, plugin management, profiles |
| `*/src/main/resources/psm-sdk-core.yaml` | Template declarations per module (templateName, factoryExpression, pathExpression) |
| `*/src/main/resources/**/*.hbs` | Handlebars template files for Java source generation |
| `*/src/main/java/**/*Helper.java` | `@TemplateHelper` classes exposing static methods to templates |
| `logback-test.xml` | Logging configuration for test executions |
| `.github/workflows/build.yml` | Main CI build, test, and deploy pipeline |
| `.github/workflows/release.yml` | Manual release trigger workflow |

## Development Environment

**Required:**
- Java 21 JDK
- Maven 3.9.4+ (or use `./mvnw`)

**Recommended IDE settings:**
- Disable Java auto-formatting (project uses its own conventions)
- Disable organize imports on save
- Disable auto-build (builds are Maven-driven)
- See `.vscode/settings.json` or `.zed/settings.json` for pre-configured settings

## Git Workflow

- **Main Branch:** `develop`
- **Release Branch:** `master` (contains latest released version)
- **Versioning:** CI-friendly `${revision}` property (default `1.0.0-SNAPSHOT`); develop builds use `major.minor.qualifier.date_commitId_branchName` format
- **Branch naming:** `feature/JNG-xxx_summary`, `bugfix/JNG-xxx_summary`, `release/X.Y-betaN`
- **Every commit must reference a JIRA ticket** in format `JNG-xxx`

## Important Notes

1. All modules produce OSGi bundles (packaging: `bundle`) and export under `hu.blackbelt.judo.psm.generator.sdk.core`
2. Helper methods must be `public static` (and often `synchronized` when caching state) to be accessible from Handlebars templates via SpEL
3. The `psm-sdk-core.yaml` `factoryExpression` determines which PSM model elements a template applies to — these are SpEL expressions like `#allDaoTransferObjectType(#model)` that call helper methods
4. The test module generates and compiles code from 28+ PSM test models; if a template change breaks generation, the test build will fail at compile time
5. Surefire is configured with `--add-opens` flags for Java 21 module system compatibility
6. The `common` module defines no templates of its own — it provides shared `.hbs` partials used by other modules

## Related Documentation

- [README.md](README.md) — Project overview and usage example
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development setup and contribution guidelines
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD workflow documentation and branching strategy
- [judo-psm-archetype plugin](https://github.com/BlackBeltTechnology/judo-psm-archetype) — The Maven plugin that drives code generation
