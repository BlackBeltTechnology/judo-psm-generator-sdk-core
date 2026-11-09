# AGENTS.md — `judo-psm-generator-sdk-core-api/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/api`

Handlebars template helpers (`@TemplateHelper`) of the SDK API generator. Reactor map: module-root `AGENTS.md`.

| File | Purpose |
|---|---|
| `JavaNamespaceHelper.java` | Java names/namespaces for PSM elements. `fqName(Namespace,separator,safeName)` memoized per run via `ModelHelper.cached` (was static Guava cache, strong EObject keys, never cleared). See change: JNG-6430 |
| `ModelHelper.java` | Model-wide streams for templates. `modelWrapper(Model)` built once per run per (ResourceSet, URI) under the class lock (constructing `PsmModelResourceSupport` mutates the ResourceSet); package-private `cached(anchor,key,loader)` → `ModelCache.get(anchor.eResource().getResourceSet(), …)`, keys `Arrays.asList("sdk-core.<name>", …)`. See change: JNG-6430 |
| `ObjectTypeHelper.java` | Classifies `TransferObjectType`. `isMetadataType`/`isGetRangeInputType` look up per-run identity sets (GET_METADATA outputs + their relation targets / GET_RANGE inputs) instead of scanning all operations per call; `getEntity`/`isEntity` use a per-run default-representation → entity map (first wins). See change: JNG-6430 |
| `OperationHelper.java` | Operation naming/signature helpers. `operationInfo(TransferOperation)` memoized per run via `ModelHelper.cached` (was static Guava cache). See change: JNG-6430 |
| `StaticNavigationHelper.java` | Static-navigation helpers. `staticNavigationTargetTransferObjectType` picks the target entity's transfer object order-independently: skips `MappedActorType` (no Attribute/Mask/QueryCustomizer generated), prefers ESM default TO (`_default_transferobjecttypes` package tree, entity name), else first in model order. Was `findAny` → picked actor on Zeta PSM order (rackinspect SDK compile failure). See change: split-etl-artifacts. |
