package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType;
import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.Relation;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.derived.ReferenceAccessor;
import hu.blackbelt.judo.meta.psm.measure.MeasuredType;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.namespace.Package;
import hu.blackbelt.judo.meta.psm.service.*;
import hu.blackbelt.judo.meta.psm.support.PsmModelResourceSupport;
import hu.blackbelt.judo.meta.psm.type.*;
import lombok.extern.java.Log;
import org.eclipse.emf.ecore.EObject;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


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

    public static String lowerCase(String string) {
        return string.toLowerCase();
    }

    public static String upperCase(String string) {
        return string.toUpperCase();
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

    public static Boolean isActorType(TransferObjectType transferObjectType) {
        return transferObjectType.getActorType() != null;
    }

    public static Boolean isOptional(TransferObjectType transferObjectType) {
        return transferObjectType.isOptional();
    }

    public static Boolean isQueryCustomizer(TransferObjectType transferObjectType) {
        return transferObjectType.isQueryCustomizer();
    }


    public static <T>  T getSpecifiedContainer(EObject object, Class<T> clazz) {
        EObject root = object;
        while (root.eContainer() != null) {
            if (clazz.isAssignableFrom(root.getClass())) {
                return (T) root;
            }
            root = root.eContainer();
        }
        if (clazz.isAssignableFrom(root.getClass())) {
            return (T) root;
        }
        return null;
    }

    public static Boolean isMetadataType(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceTransferOperation()
                .anyMatch(o ->
                        o.getBehaviour() != null
                        && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.GET_METADATA
                        && o.getOutput() != null
                        && (o.getOutput().getType().equals(transferObjectType)
                                || o.getOutput().getType().getRelations().stream().anyMatch(r -> r.getTarget().equals(transferObjectType)))
                );
    }

    public static Boolean isGetRangeInputType(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceTransferOperation()
                .anyMatch(o ->
                        o.getBehaviour() != null
                                && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.GET_RANGE
                                && o.getInput() != null
                                && o.getInput().getType().equals(transferObjectType)
                );
    }

    public static Boolean isDao(TransferObjectType transferObjectType) {
        return !isOptional(transferObjectType)
                //&& !isActorType(transferObjectType)
                && !(transferObjectType instanceof AbstractActorType)
                && !transferObjectType.isQueryCustomizer()
                && !isMetadataType(transferObjectType)
                && !isGetRangeInputType(transferObjectType);
    }

    public static List<TransferObjectType> allDaoTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(PsmModelHelper::isDao)
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allOperationTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(PsmModelHelper::isDao)
                .filter(t -> t.getOperations().stream().filter(o -> o.getBehaviour() != null).count() > 0)
                .collect(Collectors.toList());
    }

    public static Boolean hasReuturn(TransferOperation transferOperation) {
        return transferOperation.getOutput() != null;
    }

    public static Boolean isBoundOperation(TransferOperation transferOperation) {
        return transferOperation instanceof BoundTransferOperation;
    }

    public static Boolean hasParam(TransferOperation transferOperation) {
        return transferOperation.getInput() != null;
    }

    public static List<TransferObjectType> allUnmappedTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceUnmappedTransferObjectType().collect(Collectors.toList());
    }

    public static List<TransferObjectType> allTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType().collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allTransferRelationForQuery(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectRelation()
                .filter(r -> (!r.isEmbedded() || isDerived(r)) && r.isCollection())
                .filter(r -> isDao((TransferObjectType) r.eContainer()))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> transferRelationsForQuery(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> (!r.isEmbedded() || isDerived(r)) && r.isCollection())
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allEmbeddedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream().filter(r -> r.isEmbedded() && !isParametrizedRelation(r)).collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allParametrizedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream().filter(r -> isParametrizedRelation(r)).collect(Collectors.toList());
    }

    public static List<TransferAttribute> allAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream().filter(a -> !isParametrizedAttribute(a)).collect(Collectors.toList());
    }

    public static List<TransferAttribute> allParametrizedAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream().filter(a -> isParametrizedAttribute(a)).collect(Collectors.toList());
    }

    public static List<TransferOperation> sdkOperations(TransferObjectType transferObjectType) {
        return transferObjectType.getOperations().stream().filter(o -> o.getBehaviour() != null).collect(Collectors.toList());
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


    public static String queryCustomizerName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()) + "QueryCustomizer");
    }

    public static String relationQueryCustomizerName(TransferObjectRelation transferObjectRelation) {
        return StringUtils.capitalize(safeName(transferObjectRelation.getName()) + "RelationQueryCustomizer");
    }


    public static String dtoFqName(TransferObjectType transferObjectType) {
        return dtoPackageName(transferObjectType) + "." + safeName(transferObjectType.getName());
    }

    public static String relationQueryCustomizerFqName(TransferObjectRelation transferObjectRelation) {
        return relationQueryCustomizerPackageName(transferObjectRelation)
                + "." + relationQueryCustomizerName(transferObjectRelation);
    }

    public static String queryCustomizerFqName(TransferObjectType transferObjectType) {
        return queryCustomizerPackageName(transferObjectType)
                + "." + queryCustomizerName(transferObjectType);
    }

    public static String enumFqName(EnumerationType enumerationType) {
        return enumPackageName(enumerationType) + "." + safeName(enumerationType.getName());
    }


    public static String daoPackageName(TransferObjectType transferObjectType) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") +
                safeFqName((Namespace) transferObjectType.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".") +
                '.' + safeName(transferObjectType.getName().toLowerCase());
    }

    public static String dtoPackageName(TransferObjectType transferObjectType) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") +
                safeFqName((Namespace) transferObjectType.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".") +
                '.' + safeName(transferObjectType.getName()).toLowerCase();
    }

    public static String enumPackageName(EnumerationType enumerationType) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") +
                safeFqName((Namespace) enumerationType.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".") +
                '.' +  safeName(enumerationType.getName()).toLowerCase();
    }

    public static String queryCustomizerPackageName(TransferObjectType transferObjectType) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") +
                safeFqName((Namespace) transferObjectType.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".") +
                '.' + safeName(transferObjectType.getName().toLowerCase());
    }

    public static String relationQueryCustomizerPackageName(TransferObjectRelation transferObjectRelation) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") +
                safeFqName((Namespace) transferObjectRelation.eContainer().eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".") +
                '.' + safeName(((TransferObjectType) transferObjectRelation.eContainer()).getName().toLowerCase());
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
        if (transferAttribute.getDataType() instanceof StringType) {
            return "java.lang.String";
        } else if (transferAttribute.getDataType() instanceof PasswordType) {
            return "java.lang.String";
        } else if (transferAttribute.getDataType() instanceof BooleanType) {
            return "java.lang.Boolean";
        } else if (transferAttribute.getDataType() instanceof DateType) {
                return "java.time.LocalDate";
        } else if (transferAttribute.getDataType() instanceof TimestampType) {
            return "java.time.OffsetDateTime";
        } else if (transferAttribute.getDataType() instanceof TimeType) {
            return "java.time.LocalTime";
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
        } else if (transferAttribute.getDataType() instanceof EnumerationType) {
            return enumFqName((EnumerationType) transferAttribute.getDataType());
        } else if (transferAttribute.getDataType() instanceof MeasuredType) {
            if (transferAttribute.getDataType().isInteger()) {
                return  "java.lang.Integer";
            } else if (transferAttribute.getDataType().isInteger()) {
                return "java.math.BigDecimal";
            }
        } else if (transferAttribute.getDataType() instanceof BinaryType) {
            return "hu.blackbelt.judo.dispatcher.api.FileType";
        }
        return "java.lang.Object";
    }

    public static Optional<AssociationEnd> associationEnd(TransferObjectRelation transferObjectRelation) {
        if (transferObjectRelation.getBinding() != null && transferObjectRelation.getBinding() instanceof AssociationEnd) {
            return Optional.of((AssociationEnd) transferObjectRelation.getBinding());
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
        if (PsmModelHelper.isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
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
        if (PsmModelHelper.isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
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
        if (PsmModelHelper.isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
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
        if (PsmModelHelper.isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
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
        if (PsmModelHelper.isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getUpper() == -1) {
            return true;
        }
        return false;
    }

    public static Boolean isDerived(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null && !(transferObjectRelation.getBinding() instanceof ReferenceAccessor);
    }

    public static Boolean isParametrizedAttribute(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && ((PrimitiveAccessor) transferAttribute.getBinding()).getGetterExpression().getParameterType() != null;
    }

    public static Boolean isParametrizedRelation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null
                && (transferObjectRelation.getBinding() instanceof ReferenceAccessor)
                && ((ReferenceAccessor) transferObjectRelation.getBinding()).getGetterExpression().getParameterType() != null;
    }

    public static String getRelationParameterType(TransferObjectRelation transferObjectRelation) {
        if (isParametrizedRelation(transferObjectRelation)) {
            TransferObjectType parameterType = ((ReferenceAccessor) transferObjectRelation.getBinding())
                    .getGetterExpression().getParameterType();
            return dtoFqName(parameterType);
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + safeFqName(((TransferObjectType) transferObjectRelation.eContainer()).getNamespace())
                    + "." + transferObjectRelation.getName());
        }
    }

    public static String getAttributeParameterType(TransferAttribute transferAttribute) {
        if (isParametrizedAttribute(transferAttribute)) {
            TransferObjectType parameterType = ((PrimitiveAccessor) transferAttribute.getBinding())
                    .getGetterExpression().getParameterType();
            return dtoFqName(parameterType);
        } else {
            throw new IllegalArgumentException("PARAMETER TYPE - "
                    + safeFqName(((TransferObjectType) transferAttribute.eContainer()).getNamespace())
                    + "." + transferAttribute.getName());
        }
    }

}
