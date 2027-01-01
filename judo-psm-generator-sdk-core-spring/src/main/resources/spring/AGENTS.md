# AGENTS.md — `judo-psm-generator-sdk-core-spring/src/main/resources/spring`

Handlebars templates for the Spring Boot integration: the auto-configuration registration files and the `@Configuration` class that declares the DAO beans.

| File | Purpose |
| --- | --- |
| `AutoConfiguration.imports.hbs` | Generated `AutoConfiguration.imports` naming `{{ springDaoProviderModuleImplName self }}`. Header lines echo `template.factoryExpression`, `template.pathExpression`, `template.templateName` and `template.templateBaseUri`. With an empty Spring prefix the name begins with a dot (see the SpringHelper class in the sibling Java directory). |
| `spring-dao-provider.java.hbs` | Template for the `@Configuration` class `{{ springDaoProviderModuleName self }}`. Autowires `DAO`, `AsmModel` and `PayloadValidator` fields. Declares one `@Bean` per DAO (`allDaoTransferObjectType`), static navigation (`allStaticNavigation`) and static data (`allStaticData`). The package line is the bare `{{ springPackageName }}` helper, with no empty-prefix check. |
| `spring.factories.hbs` | Generated `spring.factories` with one `EnableAutoConfiguration` entry naming `{{ springDaoProviderModuleImplName self }}`. Same generated-file header as `AutoConfiguration.imports.hbs`. |
