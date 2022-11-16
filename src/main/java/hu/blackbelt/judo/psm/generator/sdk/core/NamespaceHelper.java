package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.namespace.Package;

import java.util.Arrays;
import java.util.Optional;

public class NamespaceHelper {

    public static String safeName(String str) {
        if (Arrays.asList(
                "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
                "continue", "default", "do", "double", "else", "enum", "exports", "extends",
                "final", "finally", "float", "for", "if", "implements", "import", "instanceof",
                "long", "module", "native", "new", "package", "private", "protected",
                "public", "requires", "return", "short", "static", "strictfp", "super",
                "switch", "synchronized", "this", "throw", "throws", "transient", "try",
                "void", "volatile", "while", "true", "null", "false", "var", "const", "goto",
                "class", "Class", "int", "interface").contains(str)) {
            return str + "_";
        } else {
            return str;
        }
    }

    public static String fqName(final Namespace namespace, String separator, boolean safeName) {
        if (namespace instanceof Model) {
            if (safeName) {
                return safeName(namespace.getName());
            } else {
                return namespace.getName();
            }
        } else if (namespace instanceof Package) {
            final Optional<Namespace> containerNamespace = PsmUtils.getNamespaceOfPackage((Package) namespace);
            if (containerNamespace.isPresent()) {
                if (safeName) {
                    return fqName(containerNamespace.get(), separator, safeName) + separator + safeName(namespace.getName());
                } else {
                    return fqName(containerNamespace.get(), separator, safeName) + separator + namespace.getName();
                }
            } else {
                // relative path is returned
                if (safeName) {
                    return separator + safeName(namespace.getName());
                } else {
                    return separator + namespace.getName();
                }
            }
        } else {
            throw new IllegalArgumentException("Invalid namespace");
        }
    }

    public static String namedElementPackageName(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), ".", true).toLowerCase() +
                '.' + safeName(namedElement.getName().toLowerCase());
    }
    public static String namedElementParentPath(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), "/", true).toLowerCase() +
                '/' + safeName(namedElement.getName().toLowerCase());
    }

    public static String namedElementLogicalName(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), PsmUtils.NAMESPACE_SEPARATOR, false) +
                PsmUtils.NAMESPACE_SEPARATOR + namedElement.getName();
    }

    public static String namedElementAsmName(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), ".", false) + '.' + namedElement.getName();
    }

    public static String namedElementVariableName(NamedElement namedElement) {
        return safeName(StringUtils.uncapitalize(namedElement.getName()));
    }

}
