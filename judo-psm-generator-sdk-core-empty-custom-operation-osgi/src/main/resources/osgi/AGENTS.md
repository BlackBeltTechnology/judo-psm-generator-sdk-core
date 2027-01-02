# AGENTS.md — `judo-psm-generator-sdk-core-empty-custom-operation-osgi/src/main/resources/osgi`

OSGi stub template for custom operations. The generated stub is a `.java.default` file that the developer renames.

| File | Purpose |
| --- | --- |
| `empty-custom-operation-implementation-osgi.java.hbs` | Template of `{{ emptyCustomOperationOsgiName self }}`, an `@org.osgi.service.component.annotations.Component` that implements the transfer operation interface. The method throws `UnsupportedOperationException`. The message names `operationsExchangeFunctionsOsgiPackageName` and `operationsExchangeFunctionsOsgiName`, which the helper in this module does not define. |
