package hu.blackbelt.judo.psm.generator.sdk.core;

import hu.blackbelt.judo.meta.psm.namespace.*;

import static hu.blackbelt.judo.psm.generator.sdk.core.NamespaceHelper.*;

public class ApiHelper {

    public static String namespaceElementApiFqPath(NamespaceElement namespaceElement) {
        return ((StoredVariableHelper.getApiPrefixLocal().equals("") ? "" : StoredVariableHelper.getApiPrefixLocal() + ".")).replaceAll(".", "/")
                + fqName(namespaceElement.getNamespace(), "/", true);
    }

    public static String apiPackageName() {
        return (StoredVariableHelper.getApiPrefixLocal().equals("") ? "" : StoredVariableHelper.getApiPrefixLocal() + ".");
    }

    public static String namedElementApiPackageName(NamedElement namedElement) {
        return apiPackageName() + namedElementPackageName(namedElement);
    }

    public static String namedElementApiParentPath(NamedElement namedElement) {
        return apiPackageName().replaceAll("\\.", "/" ) + namedElementParentPath(namedElement);
    }

//    public static String namespaceElementApiFqPackage(NamespaceElement namespaceElement) {
//        return ((StoredVariableHelper.getApiPrefixLocal().equals("") ? "" : StoredVariableHelper.getApiPrefixLocal() + ".")).replaceAll(".", "/") + fqName(namespaceElement.getNamespace(), "/", true);
//
//    }

}
