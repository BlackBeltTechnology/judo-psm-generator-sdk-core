# AGENTS.md — `judo-psm-generator-sdk-core-operation/src/main/resources/operation`

Handlebars template for the functional interface of a custom operation.

| File | Purpose |
| --- | --- |
| `operation.custom.java.hbs` | Template for the `@FunctionalInterface` `{{ customOperationName self }}`. Method signature comes from `extendedMethod self` with `operationThrows self`. Javadoc takes `@param` and `@return` from `self.input` and `self.output`, using their documentation when present. |
