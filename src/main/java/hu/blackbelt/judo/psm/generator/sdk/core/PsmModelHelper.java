package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.ReferenceTypedElement;
import hu.blackbelt.judo.meta.psm.data.Relation;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.namespace.Package;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.support.PsmModelResourceSupport;
import hu.blackbelt.judo.meta.psm.type.*;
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

    public static List<TransferObjectType> allTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType().collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allEmbeddedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream().filter(r -> r.isEmbedded() && !isParametrizedRelation(r)).collect(Collectors.toList());
    }

    public static List<TransferAttribute> allAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream().filter(a -> !isParametrizedAttribute(a)).collect(Collectors.toList());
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
        return StringUtils.capitalize(safeName(transferObjectType.getName() + "Dao"));
    }

    public static String daoFqName(TransferObjectType transferObjectType) {
        return daoPackageName(transferObjectType) + "." + safeName(transferObjectType.getName() + "Dao");
    }

    public static String dtoName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()));
    }

    public static String dtoFqName(TransferObjectType transferObjectType) {
        return dtoPackageName(transferObjectType) + "." + safeName(transferObjectType.getName());
    }

    public static String daoPackageName(TransferObjectType transferObjectType) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") + "dao." + safeFqName((Namespace) transferObjectType.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".");
    }

    public static String dtoPackageName(TransferObjectType transferObjectType) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") + "dto." + safeFqName((Namespace) transferObjectType.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".");
    }

    public static Boolean isMapped(TransferObjectType transferObjectType) {
        return  (transferObjectType instanceof MappedTransferObjectType);
    }

    public static String documentation(NamedElement namedElement) {
        return namedElement.getDocumentation();
    }

    public static String packageNameToPath(String packageName) {
        return packageName.replaceAll("\\.", "/");
    }

    public static String namespaceElementFqName(NamespaceElement namespaceElement) {
        return PsmUtils.namespaceToString(namespaceElement.getNamespace());
    }

    public static String fqName(Namespace namespace) {
        return PsmUtils.namespaceToString(namespace);
    }

    public static String fqPackage(NamespaceElement namespaceElement) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") + namespaceElementFqName(namespaceElement).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".");
    }

    public static String fqPath(NamespaceElement namespaceElement) {
        return namespaceElementFqName(namespaceElement).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, "/");
    }

    public static String safeFqPackage(NamespaceElement namespaceElement) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") + namespaceElementFqName(namespaceElement).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".");
    }

    public static String safeFqPath(NamespaceElement namespaceElement) {
        return namespaceElementFqName(namespaceElement).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, "/");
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

    public static String attributeTargetType(TransferAttribute transferAttribute) {
        /*
        String relatedType = relationTargetBareType(transferObjectRelation);
        if (transferObjectRelation.isCollection()) {
            relatedType = "java.util.List<" + relatedType + ">";
        } else if (PsmModelHelper.GENERATE_OPTIONAL_TYPES &&  !transferObjectRelation.isRequired()) {
            relatedType = "java.util.Optional<" + relatedType + ">";
        }
        return relatedType;
         */

        // EnumerationType
        // StringType
        // NumericType
        /*
                if (s.precision <= 9 and s.precision > 0) {
            t.instanceClassName = "java.lang.Integer";
        } else if (s.precision <= 19 and s.precision > 9) {
            t.instanceClassName = "java.lang.Long";
        } else {
            t.instanceClassName = "java.math.BigDecimal";
        }


        if (s.precision <= 7 and s.precision > 0 and s.scale <= 4) {
            t.instanceClassName = "java.lang.Float";
        } else if (s.precision <= 15 and s.precision > 7 and s.scale <= 4) {
            t.instanceClassName = "java.lang.Double";
        } else {
            t.instanceClassName = "java.math.BigDecimal";
        }

         */

        if (transferAttribute.getDataType() instanceof DateType) {
            return "java.time.LocalDate";
        } else if (transferAttribute.getDataType() instanceof StringType) {
            return "java.lang.String";
        } else if (transferAttribute.getDataType() instanceof BooleanType) {
            return "java.lang.Boolean";
        } else if (transferAttribute.getDataType() instanceof NumericType) {
            NumericType numericType = (NumericType) transferAttribute.getDataType();
            if (numericType.isInteger()) {
                if (numericType.getPrecision() <= 9 && numericType.getPrecision() > 0) {
                    return  "java.lang.Integer";
                } else if (numericType.getPrecision() <= 19 && numericType.getPrecision() > 9) {
                    return  "java.lang.Long";
                } else {
                    return  "java.math.BigDecimal";
                }
            } else if (numericType.isDecimal()) {
                if (numericType.getPrecision() <= 7 && numericType.getPrecision() > 0 && numericType.getScale() <= 4) {
                    return "java.lang.Float";
                } else if (numericType.getPrecision() <= 15 && numericType.getPrecision() > 7 && numericType.getScale() <= 4) {
                    return "java.lang.Double";
                } else {
                    return "java.math.BigDecimal";
                }
            }

            return "java.time.LocalDate";
        }
        return "";
    }

        /*
    @greedy
    rule CreateEnumeration
    transform s : JUDOPSM!EnumerationType
    to t : ASM!EEnum {
        t.setId("(psm/" + s.getId() + ")/Enumeration");
        t.name = s.name;
        s.eContainer.asmEquivalent().eClassifiers.add(t);
        for (m in s.members) {
            var l = new ASM!EEnumLiteral;
            l.setId(t.getId() + "/Literal" + loopCount);
            l.value = m.ordinal;
            l.literal = m.name;
            l.name = m.name;
            t.eLiterals.add(l);
        }
    }

    rule CreateMeasuredAnnotationOfIntegerType
    transform s : JUDOPSM!MeasuredType
    to t : ASM!EAnnotation {
        t.setId("(psm/" + s.getId() + ")/MeasuredAnnotationOfIntegerType");
        t.source = asmUtils.getAnnotationUri("measured");

        var unit = new ASM!EStringToStringMapEntry;
        unit.setId(t.getId() + "/Unit");
        unit.key = "unit";
        unit.value = s.storeUnit.name;
        t.details.add(unit);

        var measure = new ASM!EStringToStringMapEntry;
        measure.setId(t.getId() + "/Measure");
        measure.key = "measure";
        measure.value = psmUtils.namespaceElementToString(s.storeUnit.eContainer).replace("::", ".");
        t.details.add(measure);

        if (s.isInteger()) {
            s.equivalent("CreateIntegerType").eAnnotations.add(t);
        } else if (s.isDecimal()) {
            s.equivalent("CreateDecimalType").eAnnotations.add(t);
        }
    }

    @greedy
    rule CreatePasswordType
    transform s : JUDOPSM!PasswordType
    to t : ASM!EDataType {
        // t.setId("(psm/" + s.getId() + ")/PasswordType");
        throw "Password type is not supported yet.";
    }

    @greedy
    rule CreateBinaryType
    transform s : JUDOPSM!BinaryType
    to t : ASM!EDataType {
        t.setId("(psm/" + s.getId() + ")/BinaryType");
        t.name = s.name;
        t.instanceClassName = "byte[]";

        var a = new ASM!EAnnotation();
        a.setId("(psm/" + s.getId() + ")/Constraints");
        a.source = asmUtils.getAnnotationUri("constraints");

        if (s.mimeTypes.isDefined() and not s.mimeTypes.isEmpty()) {
            var mimeTypes = new ASM!EStringToStringMapEntry;
            mimeTypes.setId(t.getId() + "/BinaryTypeMimeTypesValue");
            mimeTypes.key = "mimeTypes";
            mimeTypes.value = s.mimeTypes.concat(",");
            a.details.add(mimeTypes);
        }

        if (s.maxFileSize.isDefined() and s.maxFileSize > 0) {
            var mimeTypes = new ASM!EStringToStringMapEntry;
            mimeTypes.setId(t.getId() + "/MaxFileSizeValue");
            mimeTypes.key = "maxFileSize";
            mimeTypes.value = s.maxFileSize.asString();
            a.details.add(mimeTypes);
        }

        t.eAnnotations.add(a);
        s.eContainer.asmEquivalent().eClassifiers.add(t);
    }


    rule CreateDateType
    transform s : JUDOPSM!DateType
    to t : ASM!EDataType {
        t.setId("(psm/" + s.getId() + ")/DateType");
        t.name = s.name;
        t.instanceClassName = "java.time.LocalDate";

        s.eContainer.asmEquivalent().eClassifiers.add(t);
    }

    @greedy
    rule CreateTimestampType
    transform s : JUDOPSM!TimestampType
    to t : ASM!EDataType {
        t.setId("(psm/" + s.getId() + ")/TimestampType");
        t.name = s.name;
        t.instanceClassName = "java.time.OffsetDateTime";

        s.eContainer.asmEquivalent().eClassifiers.add(t);
    }

    @greedy
    rule CreateTimeType
    transform s : JUDOPSM!TimeType
    to t : ASM!EDataType {
        t.setId("(psm/" + s.getId() + ")/TimeType");
        t.name = s.name;
        t.instanceClassName = "java.time.LocalTime";

        s.eContainer.asmEquivalent().eClassifiers.add(t);
    }

    @greedy
    rule CreateCustomType
    transform s : JUDOPSM!CustomType
    to t : ASM!EDataType {
        guard: not s.isNumeric() and not s.isBoolean() and not s.isEnumeration() and not s.isString() and not s.isDate() and not s.isTimestamp() and not s.isTime() and not s.isKindOf(JUDOPSM!PasswordType) and not s.isKindOf(JUDOPSM!XMLType)
        t.setId("(psm/" + s.getId() + ")/CustomType");
        t.name = s.name;
        t.instanceClassName = "java.lang.Object";

        s.eContainer.asmEquivalent().eClassifiers.add(t);
    }

     */


    /*
    public static String attributeTargetBareType(TransferAttribute transferAttribute) {

        var typeName;
        if (asmUtils.isByteArray(self.eType)) {
            typeName = "hu.blackbelt.judo.dispatcher.api.FileType";
        } else if (self.eType.instanceClass.isDefined()) {
            typeName = asmUtils.safeName(self.eType.instanceClass.name);
        } else if (self.eType.isKindOf(EEnum)) {
            typeName = self.eType.getBareTypeDefinition();
        } else {
            throw "Unsupported attribute type: " + self.eType;
        }
        return typeName;
    }


     */
    public static Optional<AssociationEnd> associationEnd(TransferObjectRelation transferObjectRelation) {
        ReferenceTypedElement referenceTypedElement = transferObjectRelation.getBinding();
        if (transferObjectRelation.getBinding() != null && transferObjectRelation.getBinding() instanceof AssociationEnd) {
            return Optional.<AssociationEnd>of((AssociationEnd) transferObjectRelation.getBinding());
        }
        return Optional.empty();
    }

    public static Optional<Relation> opposite(TransferObjectRelation transferObjectRelation) {
        Optional<AssociationEnd> associationEnd = associationEnd(transferObjectRelation);
        if (associationEnd.isPresent()) {
            return Optional.ofNullable(associationEnd.get().getOpposite());
        }
        return Optional.empty();
    }

    public static Boolean isCreateAllowed(TransferObjectRelation transferObjectRelation) {
        if (PsmModelHelper.isDerived(transferObjectRelation)) {
            return false;
        }
        Optional<Relation> opposite = opposite(transferObjectRelation);
        if (opposite.isPresent() && opposite.get().getCardinality().getLower() == 1) {
            return false;
        } else {
            return true;
        }
    }

    public static Boolean isSetAllowed(TransferObjectRelation transferObjectRelation) {
        if (PsmModelHelper.isDerived(transferObjectRelation)) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getLower() == 0) {
            Optional<Relation> opposite = opposite(transferObjectRelation);
            if (opposite.isPresent() && opposite.get().getCardinality().getLower() == 1) {
                return false;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    public static Boolean isUnsetAllowed(TransferObjectRelation transferObjectRelation) {
        if (PsmModelHelper.isDerived(transferObjectRelation)) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getLower() == 0) {
            Optional<Relation> opposite = opposite(transferObjectRelation);
            if (opposite.isPresent() && opposite.get().getCardinality().getLower() == 1) {
                return false;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    public static Boolean isAddAllowed(TransferObjectRelation transferObjectRelation) {
        if (PsmModelHelper.isDerived(transferObjectRelation)) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getUpper() == -1) {
            return true;
        }
        return false;
    }

    public static Boolean isRemoveAllowed(TransferObjectRelation transferObjectRelation) {
        if (PsmModelHelper.isDerived(transferObjectRelation)) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getUpper() == -1) {
            return true;
        }
        return false;
    }


    public static Boolean isDerived(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null && !(transferObjectRelation.getBinding() instanceof Relation);
    }

    public static Boolean isParametrizedAttribute(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && ((PrimitiveAccessor) transferAttribute.getBinding()).getGetterExpression().getParameterType() != null;
    }

    public static Boolean isParametrizedRelation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null
                && (transferObjectRelation.getBinding() instanceof PrimitiveAccessor)
                && ((PrimitiveAccessor) transferObjectRelation.getBinding()).getGetterExpression().getParameterType() != null;
    }

    /*
    @cached
operation ASM!EReference isSetAllowed() : Boolean {
    if (self.derived) {
       return false;
    }
    if (self.eOpposite <> null and  self.eOpposite.lowerBound == 1) {
        return false;
    } else {
        return true;
    }
}

@cached
operation ASM!EReference isCreateAllowed() : Boolean {
    if (self.derived) {
       return false;
    }
    if (self.eOpposite <> null and  self.eOpposite.lowerBound == 1) {
        return false;
    } else {
        return true;
    }
}

@cached
operation ASM!EReference isUnsetAllowed() : Boolean {
    if (self.derived) {
       return false;
    }
    if (self.lowerBound == 0) {
        if (self.eOpposite <> null and  self.eOpposite.lowerBound == 1) {
            return false;
        } else {
            return true;
        }
    } else {
        return false;
    }
}

@cached
operation ASM!EReference isAddAllowed() : Boolean {
    if (self.derived) {
       return false;
    }
    if (self.upperBound == -1) {
        return true;
    }
    return false;
}

@cached
operation ASM!EReference isRemoveAllowed() : Boolean {
    if (self.derived) {
       return false;
    }
    if (self.upperBound == -1) {
        return true;
    }
    return false;
}
     */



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
