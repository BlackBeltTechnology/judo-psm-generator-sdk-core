package hu.blackbelt.judo.psm.generator.sdk.core;

public class StoredVariableHelper {

    private static ThreadLocal<String> apiPrefixLocal = new ThreadLocal<>();
    private static ThreadLocal<String> implPrefixLocal = new ThreadLocal<>();
    private static ThreadLocal<Boolean> generateOptionalTypesLocal = new ThreadLocal<>();

    private static ThreadLocal<Boolean> generatePayloadValidatorLocal = new ThreadLocal<>();

    public static synchronized String setApiPrefix(String prefix) {
        if (apiPrefixLocal.get() == null) {
            apiPrefixLocal.set(prefix);
        } else if (!apiPrefixLocal.get().equals(prefix)) {
            throw new IllegalStateException("API Prefix already set with different value");
        }
        return "";
    }

    public static synchronized String getApiPrefixLocal() {
        if (apiPrefixLocal.get() == null) {
            return "";
        } else {
            return apiPrefixLocal.get();
        }
    }

    public static synchronized String setImplPrefix(String prefix) {
        if (implPrefixLocal.get() == null) {
            implPrefixLocal.set(prefix);
        } else if (!implPrefixLocal.get().equals(prefix)) {
            throw new IllegalStateException("Impl Prefix already set with different value");
        }
        return "";
    }

    public static synchronized String getImplPrefixLocal() {
        if (implPrefixLocal.get() == null) {
            return "";
        } else {
            return implPrefixLocal.get();
        }
    }
    
    public static synchronized String setGenerateOptionalTypes(String generateOptionalTypesPar) {
        if (generateOptionalTypesLocal.get() == null) {
            generateOptionalTypesLocal.set(Boolean.parseBoolean(generateOptionalTypesPar));
        } else if (!generateOptionalTypesLocal.get().equals(Boolean.parseBoolean(generateOptionalTypesPar))) {
            throw new IllegalStateException("Generate Optional Types already set with different value");
        }
        return "";
    }

    public static synchronized Boolean isGenerateOptionalTypes() {
        if (generateOptionalTypesLocal.get() == null) {
            return false;
        } else {
            return generateOptionalTypesLocal.get();
        }
    }

    public static synchronized String setGeneratePayloadValidator(String generateOptionalTypesPar) {
        if (generatePayloadValidatorLocal.get() == null) {
            generatePayloadValidatorLocal.set(Boolean.parseBoolean(generateOptionalTypesPar));
        } else if (!generatePayloadValidatorLocal.get().equals(Boolean.parseBoolean(generateOptionalTypesPar))) {
            throw new IllegalStateException("Generate Payload Validator already set with different value");
        }
        return "";
    }

    public static synchronized Boolean isGeneratePayloadValidator() {
        if (generatePayloadValidatorLocal.get() == null) {
            return false;
        } else {
            return generatePayloadValidatorLocal.get();
        }
    }

}
