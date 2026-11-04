# AGENTS.md — `judo-psm-generator-sdk-core-api/src/test/java/hu/blackbelt/judo/psm/generator/sdk/core/api`

| File | Purpose |
|---|---|
| `StaticNavigationHelperTest.java` | Target TO choice independent of PSM order: default TO wins over actor/service TOs in Zeta order; no default package → first non-actor; actor alone → `IllegalArgumentException`. See change: split-etl-artifacts. |
