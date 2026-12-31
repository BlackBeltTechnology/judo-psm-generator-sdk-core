# AGENTS.md — `judo-psm-generator-sdk-core-api/src/test/java/hu/blackbelt/judo/psm/generator/sdk/core/api`

| File | Purpose |
|---|---|
| `RelationHelperTest.java` | `isAddAllowed` / `isRemoveAllowed` per cardinality: remove for `-1` and for upper > 1 unless lower = upper. See change: JNG-6542. |
| `StaticNavigationHelperTest.java` | Target TO choice independent of PSM order: default TO wins over actor/service TOs in Zeta order; no default package → first non-actor; actor alone → `IllegalArgumentException`. See change: split-etl-artifacts. |
