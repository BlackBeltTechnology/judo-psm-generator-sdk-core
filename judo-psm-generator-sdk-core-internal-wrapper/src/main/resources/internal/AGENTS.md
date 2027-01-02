# AGENTS.md — `judo-psm-generator-sdk-core-internal-wrapper/src/main/resources/internal`

Handlebars templates that generate the internal wrapper classes: the DTO operations dispatcher wrapper and the operation exchange functions.

| File | Purpose |
| --- | --- |
| `dto.dispatcher.wrapper.java.hbs` | Template for `{{ operationsDispatcherWrapperName self }}`. Each operation method runs `{{{ wrapperImpl operation }}}` in a try block. When `hasFaults` is set, `BusinessException` is mapped to the matching declared fault type; an unmatched one is wrapped in `IllegalStateException`. `RuntimeException` is logged and rethrown. `bindDispatcher` sets the `dispatcher` field. |
| `operation.exchange.functions.java.hbs` | Template for `{{ operationsExchangeFunctionsName self }}`, a `Function<Payload, Payload>`. Calls `{{{ exchangeFunctionImpl self }}}`. With faults, each caught fault is returned as a `_fault` map holding `_errorCode`, `_cause` and `_type`. `bindOperation` sets the `operation` field. |
