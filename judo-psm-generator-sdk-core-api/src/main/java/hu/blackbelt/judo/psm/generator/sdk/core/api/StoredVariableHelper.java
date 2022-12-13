package hu.blackbelt.judo.psm.generator.sdk.core.api;

import java.util.Map;

/**
 * The handlebars context inaccessible in helpers / value resolvers
 * because there is no state for them. The ThreadLocal is used
 * to init variable values from template execution.
 */
public class StoredVariableHelper {

    public static void bindContext(Map<String, ?> context) {
        ThreadLocalContextHolder.bindContext(context);
    }

    public static synchronized String getApiPrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("apiPrefix");
    }

    public static synchronized Boolean isGenerateOptionalTypes() {
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable("generateOptionalTypes"));
    }

    public static synchronized Boolean isGeneratePayloadValidator() {
        return Boolean.parseBoolean((String) ThreadLocalContextHolder.getVariable("generatePayloadValidator"));
    }
}
