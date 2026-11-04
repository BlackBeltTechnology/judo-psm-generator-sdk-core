# AGENTS.md — `judo-psm-generator-sdk-core-api/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/api`

Handlebars template helpers (`@TemplateHelper`) of the SDK API generator. Reactor map: module-root `AGENTS.md`.

| File | Purpose |
|---|---|
| `StaticNavigationHelper.java` | Static-navigation helpers. `staticNavigationTargetTransferObjectType` picks the target entity's transfer object order-independently: skips `MappedActorType` (no Attribute/Mask/QueryCustomizer generated), prefers ESM default TO (`_default_transferobjecttypes` package tree, entity name), else first in model order. Was `findAny` → picked actor on Zeta PSM order (rackinspect SDK compile failure). See change: split-etl-artifacts. |
