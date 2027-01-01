# AGENTS.md — `judo-psm-generator-sdk-core-osgi/src/main/java/hu/blackbelt/judo/psm/generator/sdk/core/osgi`

Java package of the OSGi template helper. `JavaOsgiHelper` supplies the class, package and file names used by the templates in `src/main/resources/osgi`.

| File | Purpose |
| --- | --- |
| `JavaOsgiHelper.java` | `@TemplateHelper` with OSGi names: `osgiPackageName()`, `namedElementOsgiFqName(...)`, `daoOsgiName(...)`, `operationsCapabilityOsgiFqName(...)`. `osgiPackageName()` calls `.equals("")` on the `osgiPrefix` thread-local. The capability FqName uses the operation's own package, not `eContainer()`. |
