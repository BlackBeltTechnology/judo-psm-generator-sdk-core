package hu.blackbelt.judo.psm.generator.sdk.core.api;

import java.util.Map;

/**
 * The handlebars context inaccessible in helpers / value resolvers
 * because there is no state for them. The ThreadLocal is used
 * to init variable values from template execution.
 */
public class StoredVariableHelper {
    private static ThreadLocal<Map<String, ?>> contextLocal = new ThreadLocal<>();

    public static void bindContext(Map<String, ?> context) {
        contextLocal.set(context);
    }

    public static synchronized String getApiPrefixLocal() {
        if (contextLocal.get() == null) {
            System.out.println("Could not retrieve contextLocal - getApiPrefixLocal");
            throw new RuntimeException("Could not retrieve contextLocal");
        } else {
            return (String) contextLocal.get().get("apiPrefix");
        }
    }

    public static synchronized String getImplPrefixLocal() {
        if (contextLocal.get() == null) {
            System.out.println("Could not retrieve contextLocal - getImplPrefixLocal");
            throw new RuntimeException("Could not retrieve contextLocal");
        } else {
            return (String) contextLocal.get().get("implPrefix");
        }
    }

    public static synchronized Boolean isGenerateOptionalTypes() {
        if (contextLocal.get() == null) {
            System.out.println("Could not retrieve contextLocal isGenerateOptionalTypes");
            throw new RuntimeException("Could not retrieve contextLocal");
        } else {
            return Boolean.parseBoolean((String) contextLocal.get().get("generateOptionalTypes"));
        }
    }

    public static synchronized Boolean isGeneratePayloadValidator() {
        if (contextLocal.get() == null) {
            System.out.println("Could not retrieve contextLocal isGeneratePayloadValidator");
            throw new RuntimeException("Could not retrieve contextLocal");
        } else {
            return Boolean.parseBoolean((String) contextLocal.get().get("generatePayloadValidator"));
        }
    }
}
