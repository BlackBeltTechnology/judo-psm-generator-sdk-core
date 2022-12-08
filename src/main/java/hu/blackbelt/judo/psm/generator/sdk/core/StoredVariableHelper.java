package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.Context;

/**
 * The handlebars context inaccessible in helpers / value resolvers
 * because there is no state for them. The ThreadLocal is used
 * to init variable values from template execution.
 */
public class StoredVariableHelper {
    private static ThreadLocal<Context> contextLocal = new ThreadLocal<>();

    public static void bindContext(Context context) {
        contextLocal.set(context);
    }

    public static synchronized String getApiPrefixLocal() {
        if (contextLocal.get() == null) {
            return "";
        } else {
            return (String) contextLocal.get().get("apiPrefix");
        }
    }

    public static synchronized String getImplPrefixLocal() {
        if (contextLocal.get() == null) {
            return "";
        } else {
            return (String) contextLocal.get().get("implPrefix");
        }
    }

    public static synchronized Boolean isGenerateOptionalTypes() {
        if (contextLocal.get() == null) {
            return false;
        } else {
            return Boolean.parseBoolean((String) contextLocal.get().get("generateOptionalTypes"));
        }
    }

    public static synchronized Boolean isGeneratePayloadValidator() {
        if (contextLocal.get() == null) {
            return false;
        } else {
            return Boolean.parseBoolean((String) contextLocal.get().get("generatePayloadValidator"));
        }
    }
}
