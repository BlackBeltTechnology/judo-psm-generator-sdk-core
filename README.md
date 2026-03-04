# JUDO PSM Generator SDK Core

A Handlebars-based Java code generator that transforms PSM (Platform-Specific Model) definitions into a complete SDK core layer — including DAOs, DTOs, builders, enumerations, query customizers, static navigation accessors, operation handlers, and dependency injection wiring for Guice, Spring, and OSGi.

## How It Works

The generator reads a PSM model (an EMF-based model describing your application's data types, services, and operations) and produces Java source files organized into API and implementation layers. Each module contributes template definitions via a `psm-sdk-core.yaml` configuration file, and the `judo-psm-generator-maven-plugin` orchestrates the generation process.

### Generation Pipeline

```mermaid
flowchart LR
    PSM["PSM Model\n(.model file)"] --> Plugin["judo-psm-generator\n-maven-plugin"]
    YAML["psm-sdk-core.yaml\n(template configs)"] --> Plugin
    Helpers["*Helper.java\n(SpEL functions)"] --> Plugin
    HBS[".hbs Templates\n(Handlebars)"] --> Plugin
    Plugin --> Java["Generated Java\nSource Files"]
```

Each template entry in `psm-sdk-core.yaml` specifies:

| Field | Purpose |
|-------|---------|
| `templateName` | Path to a `.hbs` Handlebars template file |
| `factoryExpression` | SpEL expression selecting which PSM model elements to generate for |
| `pathExpression` | SpEL expression computing the output file path |
| `actorTypeBased` | Whether generation is scoped per actor type |

### What Gets Generated

The API module alone generates 18+ artifact types per model element:

- **DAO interfaces** — data access contracts with CRUD and query methods
- **DTO classes** — transfer objects with typed fields and builders
- **DTO builders** — fluent builder pattern for each transfer object
- **Identifiers** — typed identifier classes per entity
- **Masks** — field-selection masks for partial reads
- **Enumerations** — Java enums from PSM enum types
- **Query customizers** — filter/sort/page configuration per DAO and relation
- **Static navigations & data** — accessor classes for static queries
- **Initializers** — default value setup for transfer objects
- **Exception types** — typed fault classes per fault transfer object
- **Attribute/Reference/Operation enums** — typed field-name enumerations

## Module Structure

```mermaid
graph TD
    common["common\n(shared templates)"]
    api["api\n(DAO/DTO interfaces)"]
    impl["impl\n(DAO implementations)"]
    guice["guice\n(Guice DI wiring)"]
    spring["spring\n(Spring config)"]
    osgi["osgi\n(OSGi descriptors)"]
    operation["operation\n(operation handlers)"]
    wrapper["internal-wrapper\n(internal wrappers)"]
    emptyOp["empty-custom-operation-osgi\n(stub operations)"]
    test["test\n(integration tests)"]

    api --> common
    impl --> common
    impl --> api
    guice --> common
    spring --> common
    osgi --> common
    operation --> common
    wrapper --> common
    emptyOp --> common
    test --> api
    test --> impl
    test --> guice
    test --> spring
    test --> osgi
    test --> operation
    test --> wrapper
    test --> emptyOp
```

## Usage Example

Add the generator plugin to your Maven project:

```xml
<plugin>
    <groupId>hu.blackbelt.judo.archetype</groupId>
    <artifactId>judo-psm-archetype-maven-plugin</artifactId>
    <version>${judo-psm-archetype-version}</version>
    <executions>
        <execution>
            <id>execute-psm-test-model-from-artifact</id>
            <phase>test</phase>
            <goals>
                <goal>generate</goal>
            </goals>
            <configuration>
                <uris>
                    <uri>${basedir}/src/main/resources</uri>
                </uris>
                <helpers>
                    <helper>hu.blackbelt.judo.psm.generator.sdk.core.PsmModelHelper</helper>
                </helpers>
                <type>psm-sdk-core</type>
                <psm>
                    mvn:your.group:your.artifact:your.version!model-name.model
                </psm>
                <destination>${basedir}/target/generated-test-classes/psm/sdk-core</destination>
            </configuration>
        </execution>
    </executions>
</plugin>
```

This generates a complete SDK core layer into `target/` from your PSM model artifact.

> **Note:** The `judo-psm-archetype-maven-plugin` documentation is maintained at [its own repository](https://github.com/BlackBeltTechnology/judo-psm-archetype).

## Build Commands

```bash
# Full build (all modules)
mvn clean install

# Run tests only
mvn clean test

# Build skipping tests
mvn clean install -DskipTests

# Build a single module with its dependencies
mvn clean install -pl judo-psm-generator-sdk-core-api -am
```

> **Note:** Requires Java 21 and Maven 3.9.4+. A Maven wrapper (`./mvnw`) is also available.

## Key Dependencies

```mermaid
graph LR
    subgraph External
        PSM["judo-meta-psm\n(EMF metamodel)"]
        GenCommons["judo-generator-commons\n(generator framework)"]
        DaoAPI["judo-dao-api\n(runtime DAO contracts)"]
        SDKCommon["judo-sdk-common\n(SDK utilities)"]
        HBS["Handlebars\n(template engine)"]
        SpEL["Spring Expression\nLanguage"]
    end
    subgraph "SDK Core Generator"
        Helpers["Helper classes"] --> PSM
        Helpers --> GenCommons
        Templates[".hbs templates"] --> HBS
        Config["YAML configs"] --> SpEL
        Generated["Generated code"] --> DaoAPI
        Generated --> SDKCommon
    end
```

## License

Eclipse Public License 2.0 (EPL-2.0) OR GNU General Public License v2.0 with Classpath Exception.
