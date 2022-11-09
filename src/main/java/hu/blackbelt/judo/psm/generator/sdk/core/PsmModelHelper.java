package hu.blackbelt.judo.psm.generator.sdk.core;

import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.data.Relation;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.namespace.Package;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.support.PsmModelResourceSupport;
import lombok.extern.java.Log;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;

@Log
public class PsmModelHelper {

    static public String SDK_PREFIX = "";
    static public Boolean GENERATE_OPTIONAL_TYPES = true;

    public static String setPrefix(String prefix) {
        SDK_PREFIX = prefix;
        return "";
    }

    public static String setGenerateOptionalTypes(String generateOptionalTypes) {
        GENERATE_OPTIONAL_TYPES = Boolean.parseBoolean(generateOptionalTypes);
        return "";
    }

    public static PsmModelResourceSupport modelWrapper(Model model) {
        PsmModelResourceSupport modelWrapper = PsmModelResourceSupport.psmModelResourceSupportBuilder()
                .resourceSet(model.eResource().getResourceSet()).uri(model.eResource().getURI())
                .build();
        return modelWrapper;
    }

    public static List<TransferObjectType> allMappedTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceMappedTransferObjectType().collect(Collectors.toList());
    }

    public static List<TransferObjectType> allUnmappedTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceUnmappedTransferObjectType().collect(Collectors.toList());
    }

    public static String safeFqName(final Namespace namespace) {
        if (namespace instanceof Model) {
            return namespace.getName();
        } else if (namespace instanceof Package) {
            final Optional<Namespace> containerNamespace = PsmUtils.getNamespaceOfPackage((Package) namespace);
            if (containerNamespace.isPresent()) {
                return safeFqName(containerNamespace.get()) + PsmUtils.NAMESPACE_SEPARATOR + namespace.getName();
            } else {
                // relative path is returned
                return PsmUtils.NAMESPACE_SEPARATOR + safeName(namespace.getName());
            }
        } else {
            throw new IllegalArgumentException("Invalid namespace");
        }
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

    public static String daoName(TransferObjectType transferObjectType) {
        return safeName(transferObjectType.getName() + "Dao");
    }

    public static String daoFqName(TransferObjectType transferObjectType) {
        return daoPackageName(transferObjectType) + "." + safeName(transferObjectType.getName() + "Dao");
    }

    public static String dtoName(TransferObjectType transferObjectType) {
        return safeName(transferObjectType.getName());
    }

    public static String dtoFqName(TransferObjectType transferObjectType) {
        return dtoPackageName(transferObjectType) + "." + safeName(transferObjectType.getName());
    }

    public static String daoPackageName(TransferObjectType transferObjectType) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") + safeFqName((Namespace) transferObjectType.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".");
    }

    public static String dtoPackageName(TransferObjectType transferObjectType) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") + safeFqName((Namespace) transferObjectType.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".");
    }

    public static String classDocumentation(TransferObjectType transferObjectType) {
        return transferObjectType.getDocumentation();
    }

    public static String packageNameToPath(String packageName) {
        return packageName.replaceAll("\\.", "/");
    }

    public static String fqName(NamespaceElement namespaceElement) {
        return PsmUtils.namespaceToString(namespaceElement.getNamespace());
    }

    public static String fqPackage(NamespaceElement namespaceElement) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") + fqName(namespaceElement).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".");
    }

    public static String fqPath(NamespaceElement namespaceElement) {
        return fqName(namespaceElement).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, "/");
    }

    public static String safeFqPackage(NamespaceElement namespaceElement) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") + fqName(namespaceElement).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".");
    }

    public static String safeFqPath(NamespaceElement namespaceElement) {
        return fqName(namespaceElement).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, "/");
    }

    public static String relationTargetBareType(TransferObjectRelation transferObjectRelation) {
        return dtoFqName(transferObjectRelation.getTarget());
    }

    public static String relationTargetType(TransferObjectRelation transferObjectRelation) {
        String relatedType = relationTargetBareType(transferObjectRelation);
        if (transferObjectRelation.isCollection()) {
            relatedType = "java.util.List<" + relatedType + ">";
        } else if (PsmModelHelper.GENERATE_OPTIONAL_TYPES &&  !transferObjectRelation.isRequired()) {
            relatedType = "java.util.Optional<" + relatedType + ">";
        }
        return relatedType;
    }

    public static Boolean isCreateAllowed(TransferObjectRelation transferObjectRelation) {
        if (PsmModelHelper.isDerived(transferObjectRelation)) {
            return false;
        }
        if (transferObjectRelation.get)
        if (self.eOpposite <> null and  self.eOpposite.lowerBound == 1) {
            return false;
        } else {
            return true;
        }
    }

    public static Boolean isDerived(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null && !(transferObjectRelation.getBinding() instanceof Relation);
    }

    /*

    public static String plainName(String input) {
        return input
//                .replaceAll("[^\\\\u(\\p{XDigit}{4})]", "_")
                .replaceAll("[^\\.A-Za-z0-9_]", "_").toLowerCase();
    }

    public static String cleanup(String string) {
        return string.replaceAll("[\\n\\t ]", "");
    }

    public static String pathName(String fqName) {
        return fqName
                .replaceAll("\\.", "__")
                .replaceAll("::", "__")
                .replaceAll("#", "__")
                .replaceAll("/", "__")
                .replaceAll("([a-z])([A-Z]+)", "$1_$2")
                .toLowerCase();
    }

    public static String path(String fqName) {
        String fq = pathName(fqName);
        if (fq.lastIndexOf("__") > -1) {
            return fq.substring(fq.lastIndexOf("__") + 2);
        } else {
            return fq;
        }
    }

    public static String packageName(String packageName) {
        List<String> nameTokens = stream(packageName
                .split("::"))
                .collect(Collectors.toList());
        if (nameTokens.size() > 2) {
            nameTokens.remove(0);
            nameTokens.remove(nameTokens.size() - 1);
            return nameTokens.stream()
                    .map(s -> StringUtils.capitalize(
                            stream(s.replaceAll("#", "::")
                                    .replaceAll("\\.", "::")
                                    .replaceAll("/", "::")
                                    .replaceAll("_", "::")
                                    .split("::"))
                                    .map(t -> StringUtils.capitalize(t))
                                    .collect(Collectors.joining())
                    ))
                    .collect(Collectors.joining());
        }
        return null;
    }

    public static String modelName(String fqName) {
        String[] splitted = fqName.split("::");
        return fqClass(stream(splitted)
                .map(s -> StringUtils.capitalize(s))
                .findFirst().get());
    }

    @Deprecated
    public static String fqClass(String fqName) {
        return stream(fqName.replaceAll("#", "::")
                .replaceAll("\\.", "::")
                .replaceAll("/", "::")
                .replaceAll("_", "::")
                .split("::"))
                .map(s -> StringUtils.capitalize(s))
                .collect(Collectors.joining());
    }

    public static String fqClassWithoutModel(String fqName) {
        return stream(fqName.replaceAll("#", "::")
                .replaceAll("\\.", "::")
                .replaceAll("/", "::")
                .split("::"))
                .skip(1)
                .map(s -> StringUtils.capitalize(s))
                .collect(Collectors.joining());
    }


    public static String capitalizeEL(String str) {
        if (str == null) {
            return null;
        }
        String retStr = str;
        try { // We can face index out of bound exception if the string is null
            retStr = str.substring(0, 1).toUpperCase() + str.substring(1);
        }catch (Exception e){}
        return retStr;
    }

     */
}
