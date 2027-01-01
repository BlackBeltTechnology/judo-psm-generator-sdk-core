# judo-psm-generator-sdk-core — module agent doctrine

## Module purpose

`judo-psm-generator-sdk-core` is the estate's *PSM → Java SDK* template set: it
turns an EMF PSM model (transfer object types, attributes, relations, enum
types, fault types, static navigations, static data, initializers, customizable
operations) into the entire Java source tree an application's data-access and
operation layer is made of. It ships no runtime library — its deliverables are
Handlebars `.hbs` templates, `@TemplateHelper`-annotated Java classes exposing
`public static` naming/model-walking functions to those templates, and a
`psm-sdk-core.yaml` descriptor per module binding each template to a
`factoryExpression` (which PSM elements it fires for, e.g.
`#allDaoTransferObjectType(#model)`, `#allFaultTransferObjectType(#model)`,
`#allCustomizableOperations(#model)`) and a `pathExpression` (where the output
lands, e.g. `#namedElementApiParentPath(#self) + '/' + #daoName(#self)`).

The generated code is *typed against* `judo-sdk-common`, `judo-dao-api` and
`judo-dispatcher-api` — those artifacts supply the interfaces, payload
abstractions and dispatcher contracts that the emitted DAOs, DTOs, builders,
masks, identifiers, query customizers and dispatcher wrappers implement or
consume. Consumers do not depend on this repo directly: the
`judo-psm-generator-maven-plugin` (driven from `judo-psm-archetype`-scaffolded
projects) resolves these template bundles and executes them against the
project's PSM model at build time, so a change to a `.hbs` here changes the
generated SDK of every downstream JUDO application.

Alongside the API/impl layers it emits the dependency-injection wiring for the
same model in three containers — Guice `Provider` modules, Spring
`@Configuration` plus `spring.factories` / `AutoConfiguration.imports`, and OSGi
Declarative Services components — so one PSM model yields a runnable SDK in any
of the three runtimes.

**Repository:** BlackBeltTechnology/judo-psm-generator-sdk-core ·
**Artifact:** `hu.blackbelt.judo.generator:judo-psm-generator-sdk-core`
(packaging `pom`, version `${revision}` = `1.0.0-SNAPSHOT`) ·
**License:** EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0 ·
**Java:** 21 · **Build:** Maven 3.9.4 with the bundled wrapper (`./mvnw`).

## Reactor map

The root `pom.xml` declares its `<modules>` inside the `modules` profile, which
is active unless `-DskipModules=true` is passed. Declared order is build order —
`common` first, because every other template module inherits its shared
partials.

<modules>
  <module>judo-psm-generator-sdk-core-common</module>
  <module>judo-psm-generator-sdk-core-api</module>
  <module>judo-psm-generator-sdk-core-impl</module>
  <module>judo-psm-generator-sdk-core-guice</module>
  <module>judo-psm-generator-sdk-core-guice-operation</module>
  <module>judo-psm-generator-sdk-core-spring</module>
  <module>judo-psm-generator-sdk-core-operation</module>
  <module>judo-psm-generator-sdk-core-internal-wrapper</module>
  <module>judo-psm-generator-sdk-core-osgi</module>
  <module>judo-psm-generator-sdk-core-test</module>
  <module>judo-psm-generator-sdk-core-empty-custom-operation-osgi</module>
</modules>

| Module | What it contributes |
|---|---|
| `judo-psm-generator-sdk-core-common` | Declares an empty `templates:` list — it generates nothing itself. It publishes `fragment.header.hbs`, the license/provenance banner every other module's templates `{{> }}`-include as their first line, so all generated sources carry identical headers. |
| `judo-psm-generator-sdk-core-api` | The public face of the generated SDK: DAO interfaces (`dao.java.hbs` — `create`/`createAll`/mask-aware overloads per mapped, non-abstract transfer object), DTOs, fluent builders, typed identifiers, field-selection masks, `*Exception` classes from fault transfer object types, Java enums from PSM enum types, per-DTO `*Attribute`/`*Reference` name enums, and the model-wide `Order` enum. Carries the largest helper set — `ModelHelper`, `JavaApiHelper`, `JavaNamespaceHelper`, `ObjectTypeHelper`, `AttributeHelper`, `RelationHelper`, `OperationHelper`, `StaticNavigationHelper`, `StaticDataHelper`, `StoredVariableHelper`. |
| `judo-psm-generator-sdk-core-impl` | The behaviour behind those interfaces: DAO implementations, query-customizer implementations (per DAO and per queryable relation), static navigation and static data query implementations, and initializer implementations that seed transfer-object defaults. Driven by `JavaImplHelper`. |
| `judo-psm-generator-sdk-core-guice` | One template, `guice-dao-provider.java.hbs`, fired once per model (`factoryExpression: #model`): a Guice module binding every generated DAO interface to its implementation via `Provider`s. Uses `GuiceHelper`. |
| `judo-psm-generator-sdk-core-guice-operation` | One template per model, `<Model>OperationModules`: initializers, operation callers and map of operation functions as Guice module, without OSGi. Needs `guice`, `operation`, `internal-wrapper`. Own artifact because generator renders every template of listed artifact, and `guice` is used without `internal-wrapper`. Uses `GuiceOperationHelper`. JNG-6510. |
| `judo-psm-generator-sdk-core-spring` | Spring Boot delivery of the same wiring: a `@Configuration` DAO-provider class plus the two discovery descriptors — `META-INF/spring.factories` and `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` — so the generated SDK auto-configures on the classpath. Uses `SpringHelper`. |
| `judo-psm-generator-sdk-core-operation` | Emits the custom operation contract (`operation.custom.java.hbs`) for every `#allCustomizableOperations(#model)` element — the interface an application developer implements to supply business logic for a PSM operation marked customizable. |
| `judo-psm-generator-sdk-core-internal-wrapper` | The bridge between generated DAOs and the dispatcher: operations-dispatcher wrapper classes per operation-bearing transfer object type, and operation exchange-function classes per exchange operation, marshalling typed SDK calls into `judo-dispatcher-api` payloads. Uses `InternalWrapperHelper`. |
| `judo-psm-generator-sdk-core-osgi` | Declarative Services components registering the generated artefacts as OSGi services — DAO components, static navigation and static data query components, initializer components, dispatcher-wrapper components, exchange-function components, and operation capability declarations. Uses `JavaOsgiHelper`. |
| `judo-psm-generator-sdk-core-test` | The correctness gate: generates from the PSM models under `src/test/resources/model` (Northwind, SalesModel, QueryModel, abstract/CRUD/action-group cases and more — 25+ models) and *compiles the output*, so a template that emits invalid Java fails the reactor rather than a downstream project's build. |
| `judo-psm-generator-sdk-core-empty-custom-operation-osgi` | Emits `.java.default` stub implementations of every customizable operation as OSGi components — scaffolding a project can copy so an unimplemented operation still resolves in a container instead of failing wiring. Uses `JavaEmptyCustomOperationOsgiHelper`. |

## Code instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer — give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Build commands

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

### Maven profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default; includes all child modules (skip with `-DskipModules=true`) |
| `sign-artifacts` | GPG-signs artifacts for release |
| `release-dummy` | Deploys to local `/tmp/` directory for testing |
| `release-judong` | Deploys snapshots to `nexus.judo.technology` |
| `release-central` | Deploys to Maven Central via OSSRH with staging |
| `generate-github-asciidoc-diagrams` | Generates PNG diagrams from AsciiDoc sources |
| `update-source-code-license` | Updates EPL-2.0 license headers in source files |

## Where things live

The root `pom.xml` is the parent reactor POM: it holds all shared dependency and
plugin management, the `${revision}` versioning, and every profile above. Test
logging configuration sits in `logback-test.xml` at the repo root and is passed
to child builds through the `logback-test-config` property.

Inside each template module the same three shapes recur:
`src/main/resources/psm-sdk-core.yaml` declares that module's templates
(`name`, `templateName`, `factoryExpression`, `pathExpression`,
`actorTypeBased`); `src/main/resources/**/*.hbs` are the Handlebars templates
themselves; `src/main/java/**/*Helper.java` are the `@TemplateHelper` classes
whose static methods the SpEL expressions and template bodies call.

CI lives under `.github/workflows/` (11 workflow files) — `build.yml` is the
main build/test/deploy pipeline, `release.yml` the manual release trigger.

## Technology stack

### Core technologies
- **Handlebars** (jknack 4.1.2) — Template engine for Java source generation
- **Spring Expression Language** (SpEL 5.0.0) — Used in factory and path expressions within `psm-sdk-core.yaml`
- **judo-meta-psm** — EMF-based Platform-Specific Model metamodel
- **judo-generator-commons** — Base generator framework providing `StaticMethodValueResolver` and `@TemplateHelper` annotation
- **judo-dao-api** / **judo-sdk-common** / **judo-dispatcher-api** — Runtime API contracts that generated code implements
- **Lombok** (1.18.48) — Annotation processing for helper classes (provided scope)
- **Google Guava** (33.4.8-jre) — Collections used by the helper classes

### Build & quality
- **Maven 3.9.4** with Maven Wrapper (`./mvnw`)
- **Maven Bundle Plugin** (Felix 5.1.2) — All modules produce OSGi bundles
- **Flatten Maven Plugin** — CI-friendly `${revision}` versioning
- **JaCoCo** (0.8.16) — Code coverage
- **SonarQube** — Static analysis (on `develop` branch)
- **Surefire** (3.5.1) — Test execution with Java 21 module opens

## Development environment

**Required:**
- Java 21 JDK
- Maven 3.9.4+ (or use `./mvnw`)

**Recommended IDE settings:**
- Disable Java auto-formatting (project uses its own conventions)
- Disable organize imports on save
- Disable auto-build (builds are Maven-driven)
- See `.vscode/settings.json` or `.zed/settings.json` for pre-configured settings

## Git workflow

- **Main branch:** `develop`
- **Release branch:** `master` (contains latest released version)
- **Versioning:** CI-friendly `${revision}` property (default `1.0.0-SNAPSHOT`); develop builds use `major.minor.qualifier.date_commitId_branchName` format
- **Branch naming:** `feature/JNG-xxx_summary`, `bugfix/JNG-xxx_summary`, `release/X.Y-betaN`
- **Every commit must reference a JIRA ticket** in format `JNG-xxx`

## Important notes

1. All modules produce OSGi bundles (packaging: `bundle`) and export under `hu.blackbelt.judo.psm.generator.sdk.core`
2. Helper methods must be `public static` (and often `synchronized` when caching state) to be accessible from Handlebars templates via SpEL
3. The `psm-sdk-core.yaml` `factoryExpression` determines which PSM model elements a template applies to — these are SpEL expressions like `#allDaoTransferObjectType(#model)` that call helper methods
4. The test module generates and compiles code from 25+ PSM test models; if a template change breaks generation, the test build will fail at compile time
5. Surefire is configured with `--add-opens` flags for Java 21 module system compatibility
6. The `common` module defines no templates of its own — it provides shared `.hbs` partials used by other modules

## Related documentation

- [README.md](README.md) — Project overview and usage example
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development setup and contribution guidelines
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD workflow documentation and branching strategy
- [judo-psm-archetype plugin](https://github.com/BlackBeltTechnology/judo-psm-archetype) — The Maven plugin that drives code generation

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

## commons-lang3 (JNG-6430)

Helpers use `org.apache.commons.lang3.StringUtils` (`capitalize`/`uncapitalize`); root `pom.xml` shared `<dependencies>` adds `commons-lang3:3.14.0` next to `handlebars`. Was handlebars' shaded `com.github.jknack.handlebars.internal.lang3`, absent in handlebars 4.4.0 → `NoClassDefFoundError` when a newer handlebars wins on the generator classpath.

<!-- dox-check -->
## Pull request check for `AGENTS.md` rows

Which files need a row: files in a directory that has an `AGENTS.md`. Files in the repository root need none, and files
in an existing directory without an `AGENTS.md` need none until it gets one; never add them to this file. A new source
directory gets its own `AGENTS.md`. Without the `kb_*` tools, search with `rg` and read the files directly.

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a deleted file that still
has a row, and in `src/` also a new file without a row, a new directory without an `AGENTS.md`, and a new row that
names a missing file. It does not ask for changes to `pom.xml` rows. With `--mode warn` in the workflow it only reports, with `--mode fail` it fails the pull request.
Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop` (`origin/master` in a repository
without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.
