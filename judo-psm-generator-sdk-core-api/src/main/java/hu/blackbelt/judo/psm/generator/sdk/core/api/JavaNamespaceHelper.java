package hu.blackbelt.judo.psm.generator.sdk.core.api;

import com.github.jknack.handlebars.ValueResolver;
import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.namespace.Package;

import java.util.*;

import static com.github.jknack.handlebars.internal.lang3.StringUtils.capitalize;

public class JavaNamespaceHelper implements ValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof NamedElement) {
            NamedElement namedElement = (NamedElement) context;
            if ("namedElementPackageName".equals(name)) {
                return namedElementPackageName(namedElement);
            } else if ("namedElementParentPath".equals(name)) {
                return namedElementParentPath(namedElement);
            } else if ("namedElementLogicalName".equals(name)) {
                return namedElementLogicalName(namedElement);
            } else if ("namedElementAsmName".equals(name)) {
                return namedElementAsmName(namedElement);
            } else if ("namedElementVariableName".equals(name)) {
                return namedElementVariableName(namedElement);
            }
        }
        return UNRESOLVED;
    }

    @Override
    public Object resolve(final Object context) {
        return UNRESOLVED;
    }

    @Override
    public Set<Map.Entry<String, Object>> propertySet(Object context) {
        return new HashSet<>();
    }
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

    public static String namedElementOriginalName(NamedElement namedElement) {
        String name = namedElement.getName();
        Optional<Annotation> originalSource = namedElement.getAnnotations().stream()
                .filter(a -> a.getName().equals("OriginalSource")).findFirst();
        if (originalSource.isPresent()) {
            Optional<AnnotationDetail> detail = originalSource.get().getDetails().stream()
                    .filter(d -> d.getName().equals("Name")).findFirst();
            if (detail.isPresent()) {
                name = detail.get().getValue();
            }
        }
        return name;
    }

    public static String namedElementPackageName(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), ".", true).toLowerCase() +
                '.' + safeName(namedElementOriginalName(namedElement).toLowerCase());
    }

    public static String namedElementParentPath(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), "/", true).toLowerCase() +
                '/' + safeName(namedElementOriginalName(namedElement).toLowerCase());
    }

    public static String namedElementLogicalName(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), PsmUtils.NAMESPACE_SEPARATOR, false) +
                PsmUtils.NAMESPACE_SEPARATOR + namedElement.getName();
    }

    public static String namedElementAsmName(NamedElement namedElement) {
        String name = namedElement.getName();
        if ((namedElement instanceof StaticData) | (namedElement instanceof StaticNavigation)) {
            name = capitalize(namedElement.getName());
        }
        return fqName((Namespace) namedElement.eContainer(), ".", false) + '.' + name;
    }

    public static String namedElementVariableName(NamedElement namedElement) {
        return safeName(StringUtils.uncapitalize(namedElement.getName()));
    }

}
