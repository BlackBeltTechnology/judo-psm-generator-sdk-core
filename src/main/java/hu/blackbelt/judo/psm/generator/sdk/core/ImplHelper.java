package hu.blackbelt.judo.psm.generator.sdk.core;

import hu.blackbelt.judo.meta.psm.namespace.NamedElement;

import static hu.blackbelt.judo.psm.generator.sdk.core.NamespaceHelper.namedElementPackageName;
import static hu.blackbelt.judo.psm.generator.sdk.core.NamespaceHelper.namedElementParentPath;

public class ImplHelper {

    public static String implPackageName() {
        return (StoredVariableHelper.getImplPrefixLocal().equals("") ? "" : StoredVariableHelper.getImplPrefixLocal() + ".");
    }

    public static String namedElementImplParentPath(NamedElement namedElement) {
        return implPackageName().replaceAll("\\.", "/" ) + namedElementParentPath(namedElement);
    }

    public static String namedElementImplPackageName(NamedElement namedElement) {
        return implPackageName() + namedElementPackageName(namedElement);
    }

}
