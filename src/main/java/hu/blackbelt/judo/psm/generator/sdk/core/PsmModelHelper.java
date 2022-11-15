package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import com.google.common.base.CaseFormat;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType;
import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.Relation;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.derived.ReferenceAccessor;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.measure.MeasuredType;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.namespace.Package;
import hu.blackbelt.judo.meta.psm.service.*;
import hu.blackbelt.judo.meta.psm.support.PsmModelResourceSupport;
import hu.blackbelt.judo.meta.psm.type.*;
import lombok.Data;
import lombok.extern.java.Log;
import org.eclipse.emf.ecore.EObject;

import java.util.*;
import java.util.concurrent.ExecutionException;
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

    public static String camelCaseToSnakeCase(String text) {
        return text != null ? CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_UNDERSCORE, text) : null;
    }

    public static String decorateWithAsterisks(String text) {
        return text.replace("\n", "\n* ");
    }

    public static Boolean notEmpty(String text) {
        return text != null && text.trim().length() > 0;
    }

    public static Boolean empty(String text) {
        return text == null || text.trim().length() == 0;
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
                && (!(transferObjectType instanceof UnmappedTransferObjectType) || transferRelationsForQuery(transferObjectType).size() > 0)
                && !transferObjectType.isQueryCustomizer()
                && !isMetadataType(transferObjectType)
                && !isGetRangeInputType(transferObjectType);
    }

    public static Boolean isFaultType(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceTransferOperation()
                .anyMatch(o ->
                        o.getFaults().stream().map(f -> f.getType()).filter(t -> t == transferObjectType).findAny().isPresent()
                );
    }

    public static List<TransferObjectType> allDaoTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(PsmModelHelper::isDao)
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allDtoTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allAttributeTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(PsmModelHelper::isDao)
                .filter(t -> t.getAttributes().size() > 0)
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allRelationTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(PsmModelHelper::isDao)
                .filter(t -> t.getRelations().size() > 0)
                .collect(Collectors.toList());
    }

    public static List<EnumerationType> allEnumType(Model model) {
        return modelWrapper(model).getStreamOfPsmTypeEnumerationType()
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allOperationTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(PsmModelHelper::isDao)
                .filter(t -> t.getOperations().stream().filter(o -> o.getBehaviour() == null).count() > 0)
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allFaultTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(PsmModelHelper::isDao)
                .filter(t -> t.getOperations().stream().filter(o -> o.getBehaviour() == null).count() > 0)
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

    public static Boolean hasFaults(TransferOperation transferOperation) {
        return transferOperation.getFaults().size() > 0;
    }

    public static String operationThrows(TransferOperation transferOperation) {
        if (hasFaults(transferOperation)) {
            return "throws " + transferOperation.getFaults().stream().map(f ->  dtoFqName(f.getType()) + "Exception").collect(Collectors.joining(", "));
        } else {
            return "";
        }
    }

    public static Boolean hasOperation(TransferObjectType transferObjectType) {
        return transferObjectType.getOperations().size() > 0;
    }

    public static Boolean hasAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().size() > 0;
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
                .filter(r -> isParametrizedRelation(r))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> transferRelationsForQuery(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> (!r.isEmbedded() || isDerived(r)) && r.isCollection())
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allEmbeddedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> r.isEmbedded()
                        && !isParametrizedRelation(r))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allEmbeddedMappedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> r.isEmbedded()
                && !isParametrizedRelation(r)
                && isMapped(r.getTarget()))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allParametrizedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> isParametrizedRelation(r))
                .collect(Collectors.toList());
    }

    public static List<TransferAttribute> allAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream().filter(a -> !isParametrizedAttribute(a)).collect(Collectors.toList());
    }

    public static List<TransferAttribute> allParametrizedAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream()
                .filter(a -> isParametrizedAttribute(a))
                .collect(Collectors.toList());
    }

    public static List<TransferOperation> sdkOperations(TransferObjectType transferObjectType) {
        return transferObjectType.getOperations().stream()
                .filter(o -> o.getBehaviour() == null)
                .collect(Collectors.toList());
    }

    public static List<StaticNavigation> allStaticNavigation(Model model) {
        return modelWrapper(model).getStreamOfPsmDerivedStaticNavigation()
                .collect(Collectors.toList());
    }

    public static List<StaticData> allStaticData(Model model) {
        return modelWrapper(model).getStreamOfPsmDerivedStaticData()
                .collect(Collectors.toList());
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

    public static String staticQueryNavigationName(StaticNavigation transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName() + "Query"));
    }


    public static String staticQueryDataName(StaticData transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName() + "Query"));
    }

    public static String daoFqName(TransferObjectType transferObjectType) {
        return daoPackageName(transferObjectType) + "." + safeName(transferObjectType.getName() + "Dao");
    }

    public static String staticQueryNavigationFqName(StaticNavigation staticNavigation) {
        return staticQueryNavigationPackageName(staticNavigation) + "." + safeName(staticNavigation.getName() + "Query");
    }

    public static String staticQueryDataFqName(StaticData staticData) {
        return staticQueryDataPackageName(staticData) + "." + safeName(staticData.getName() + "Query");
    }

    public static String className(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()));
    }


    public static String queryCustomizerName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()) + "QueryCustomizer");
    }

    public static String relationQueryCustomizerName(TransferObjectRelation transferObjectRelation) {
        return StringUtils.capitalize(((TransferObjectType) transferObjectRelation.eContainer()).getName())
                + "Relation" + StringUtils.capitalize(safeName(transferObjectRelation.getName()) + "QueryCustomizer");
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

    public static String enumName(EnumerationType enumerationType) {
        return safeName(enumerationType.getName());
    }

    public static String daoPackageName(TransferObjectType transferObjectType) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") +
                safeFqName((Namespace) transferObjectType.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".") +
                '.' + safeName(transferObjectType.getName().toLowerCase());
    }

    public static synchronized TransferObjectType staticNavigationTransferObjectType(StaticNavigation staticNavigation) {
        Model model = getSpecifiedContainer(staticNavigation, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceMappedTransferObjectType()
                .filter(o -> o.getEntityType() == staticNavigation.getTarget())
                .findAny().orElseThrow(() -> new IllegalArgumentException("Could not find TransferObjectType for " + staticNavigation.getName()));
    }

    public static synchronized DataType staticDataType(StaticData staticData) {
        return staticData.getDataType();
    }

    public static String staticQueryNavigationPackageName(StaticNavigation staticNavigation) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") +
                safeFqName((Namespace) staticNavigation.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".") +
                '.' + safeName(staticNavigation.getName().toLowerCase());
    }

    public static String staticQueryDataPackageName(StaticData staticData) {
        return (SDK_PREFIX.equals("") ? "" : SDK_PREFIX + ".") +
                safeFqName((Namespace) staticData.eContainer()).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, ".") +
                '.' + safeName(staticData.getName().toLowerCase());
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

    public static Boolean hasDocumentation(NamespaceElement namespaceElement) {
        return namespaceElement.getDocumentation() != null &&
                namespaceElement.getDocumentation().trim().length() > 0;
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

    public static String staticNavigationTargetType(StaticNavigation staticNavigation) {
        String relatedType = dtoFqName((staticNavigation.getGetterExpression().getParameterType()));
        relatedType = "java.util.List<" + relatedType + ">";
        return relatedType;
    }


    public static String attributeTargetType(TransferAttribute transferAttribute) {
        return primitiveDataType(transferAttribute.getDataType());
    }

    public static String primitiveDataType(Primitive dataType) {
        if (dataType instanceof StringType) {
            return "java.lang.String";
        } else if (dataType instanceof PasswordType) {
            return "java.lang.String";
        } else if (dataType instanceof BooleanType) {
            return "java.lang.Boolean";
        } else if (dataType instanceof DateType) {
            return "java.time.LocalDate";
        } else if (dataType instanceof TimestampType) {
            return "java.time.OffsetDateTime";
        } else if (dataType instanceof TimeType) {
            return "java.time.LocalTime";
        } else if (dataType instanceof NumericType) {
            NumericType numericType = (NumericType) dataType;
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
        } else if (dataType instanceof EnumerationType) {
            return enumFqName((EnumerationType) dataType);
        } else if (dataType instanceof MeasuredType) {
            if (dataType.isInteger()) {
                return  "java.lang.Integer";
            } else if (dataType.isInteger()) {
                return "java.math.BigDecimal";
            }
        } else if (dataType instanceof BinaryType) {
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

    public static Boolean isParametrizedStaticNavigation(StaticNavigation staticNavigation) {
        return staticNavigation.getGetterExpression().getParameterType() != null;
    }

    public static Boolean isParametrizedStaticData(StaticData staticData) {
        return staticData.getGetterExpression().getParameterType() != null;
    }

    public static Boolean isParameterTypeEmpty(TransferObjectRelation transferObjectRelation) {
        if (isParametrizedRelation(transferObjectRelation)) {
            TransferObjectType parameterType = ((ReferenceAccessor) transferObjectRelation.getBinding())
                    .getGetterExpression().getParameterType();
            return parameterType.getAttributes().size() == 0;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + safeFqName(((TransferObjectType) transferObjectRelation.eContainer()).getNamespace())
                    + "." + transferObjectRelation.getName());
        }
    }

    public static TransferObjectType relationParameterType(TransferObjectRelation transferObjectRelation) {
        if (isParametrizedRelation(transferObjectRelation)) {
            TransferObjectType parameterType = ((ReferenceAccessor) transferObjectRelation.getBinding())
                    .getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + safeFqName(((TransferObjectType) transferObjectRelation.eContainer()).getNamespace())
                    + "." + transferObjectRelation.getName());
        }
    }

    public static TransferObjectType staticNavigationParameterType(StaticNavigation staticNavigation) {
        if (isParametrizedStaticNavigation(staticNavigation)) {
            TransferObjectType parameterType = staticNavigation.getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + safeFqName(((TransferObjectType) staticNavigation.eContainer()).getNamespace())
                    + "." + staticNavigation.getName());
        }
    }

    public static TransferObjectType staticDataParameterType(StaticData staticData) {
        if (isParametrizedStaticData(staticData)) {
            TransferObjectType parameterType = staticData.getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + safeFqName(((TransferObjectType) staticData.eContainer()).getNamespace())
                    + "." + staticData.getName());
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

    private static CacheLoader<TransferOperation, Map<String, String>> operationInfoCacheLoader = new CacheLoader<TransferOperation, Map<String, String>>() {
        @Override
        public Map<String, String> load(TransferOperation key) {
            return calculateOperationInfo(key);
        }
    };

    private static LoadingCache<TransferOperation, Map<String, String>> operationInfoCache = CacheBuilder.newBuilder().build(operationInfoCacheLoader);

    private static Map<String, String> calculateOperationInfo(TransferOperation transferOperation) {
        Map<String, String> map = new HashMap<>();
        boolean opHasParam = transferOperation.getInput() != null;
        boolean opHasParamMany = opHasParam && (transferOperation.getInput().getCardinality().getUpper() == -1
                || transferOperation.getInput().getCardinality().getUpper() > 1);
        String extendedInterface = "";
        String extendedMethod = "";
        String operationMethod = "";
        String wrapperImpl = "";
        String exchangeFunctionImpl = "";
        boolean opHasReturn = transferOperation.getOutput() != null;
        var opIsBound = isBoundOperation(transferOperation);
        boolean opIsMany = opHasReturn && (transferOperation.getOutput().getCardinality().getUpper() == -1
                || transferOperation.getOutput().getCardinality().getUpper() > 1);

        if (opHasParam) {
            var inputType = dtoFqName(transferOperation.getInput().getType());
            map.put("InputTypeSingle", inputType);
            if (opHasParamMany) {
                inputType = "java.util.Collection<" + inputType + ">";
            }
            map.put("InputType", inputType);
            map.put("InputName", safeName(transferOperation.getInput().getName()));
        }
        if (opHasReturn) {
            var returnTypeName = dtoFqName(transferOperation.getOutput().getType());
            map.put("ReturnTypeSingle", returnTypeName);
            if (opIsMany) {
                returnTypeName = "java.util.Collection<" + returnTypeName + ">";
            }
            map.put("ReturnType", returnTypeName);
            map.put("ReturnName", safeName(transferOperation.getOutput().getName()));
        }
        map.put("ThisType", className((TransferObjectType) transferOperation.eContainer()));

        String opReturnTemplate = "";
        if (opIsMany) {
            opReturnTemplate =
                    "java.util.Map<String, Object> result = {Call}\n"+
                            "        java.util.Collection<java.util.Map<String, Object>> outputPayloads = (java.util.Collection<java.util.Map<String, Object>>) result.get(\"{ReturnName}\");\n" +
                            "        return outputPayloads.stream().map(payload -> fromPayload({ReturnTypeSingle}.class, payload)).collect(java.util.stream.Collectors.toList());";
        } else {
            opReturnTemplate =
                    "java.util.Map<String, Object> result = {Call}\n" +
                            "        java.util.Map<String, Object> outputPayload = (java.util.Map<String, Object>) result.get(\"{ReturnName}\");\n" +
                            "        return fromPayload({ReturnTypeSingle}.class, outputPayload);";
        }
        String exchangeReturn;
        String exchangeVariable;
        if (opHasReturn) {
            exchangeVariable = "        {ReturnType} result = ";
            exchangeReturn = "        return hu.blackbelt.judo.dao.api.Payload.map(\"{ReturnName}\", asMap(result));";
        } else {
            exchangeVariable = "";
            exchangeReturn = "        return hu.blackbelt.judo.dao.api.Payload.empty();";
        }
        String exchangeInput;
        if (opHasParam) {
            if (opHasParamMany) {
                exchangeInput = "exchange.getAsCollectionPayload(\"{InputName}\").stream().map(payload -> fromPayload({InputTypeSingle}.class, payload)).collect(java.util.stream.Collectors.toList())";
            } else {
                exchangeInput = "fromPayload({InputTypeSingle}.class, (java.util.Map<String, Object>) exchange.get(\"{InputName}\"))";
            }
        } else {
            exchangeInput = "";
        }

        String exchangeThis = "";
        if (opIsBound) {
            exchangeThis = "java.util.Map<String, Object> thisPayload = (java.util.Map<String, Object>) exchange.get(\"__this\");\n" +
                    "        {ThisType} _this = fromPayload({ThisType}.class, thisPayload);\n";
        }
        if (opIsBound && opHasParam) {
            var call = "dispatcher.callOperation(fqName, asMap(\"__identifier\", _this.get__identifier(), \"__this\", asMap(_this), \"__entityType\", _this.get__entityType(), \"{InputName}\", asMap({InputName})));";
            if (!opHasReturn) {
                extendedInterface = "java.util.function.BiConsumer<{ThisType}, {InputType}>";
                extendedMethod = "void accept({ThisType} _this, {InputType} {InputName})";
                operationMethod = "void {OpName}({ThisType} _this, {InputType} {InputName})";
                wrapperImpl = call;
                exchangeFunctionImpl =
                        exchangeThis +
                                "        operation.accept(_this,' + exchangeInput + ');\n" +
                                exchangeReturn;
            } else {
                extendedInterface = "java.util.function.BiFunction<{ThisType}, {InputType}, {ReturnType}>";
                extendedMethod = "{ReturnType} apply({ThisType} _this, {InputType} {InputName})";
                operationMethod = "{ReturnType} {OpName}({ThisType} _this, {InputType} {InputName})";
                wrapperImpl =  opReturnTemplate.replaceAll("\\{Call\\}", call);
                exchangeFunctionImpl =
                        exchangeThis +
                                exchangeVariable + "operation.apply(_this,' + exchangeInput + ');\n" +
                                exchangeReturn;
            }

        } else if (opIsBound && !opHasParam) {
            var call = "dispatcher.callOperation(fqName, asMap(\"__identifier\", _this.get__identifier(), \"__this\", asMap(_this), \"__entityType\", _this.get__entityType()));";
            if (!opHasReturn) {
                extendedInterface = "java.util.function.Consumer<{ThisType}>";
                extendedMethod = "void accept({ThisType} _this)";
                operationMethod = "void {OpName}({ThisType} _this)";
                wrapperImpl = call;
                exchangeFunctionImpl =
                        exchangeThis +
                                "        operation.accept(_this);\n" +
                                exchangeReturn;
            } else {
                extendedInterface = "java.util.function.Function<{ThisType}, {ReturnType}>";
                extendedMethod = "{ReturnType} apply({ThisType} _this)";
                operationMethod = "{ReturnType} {OpName}({ThisType} _this)";
                wrapperImpl =  opReturnTemplate.replaceAll("\\{Call\\}", call);
                exchangeFunctionImpl =
                        exchangeThis +
                                exchangeVariable + "operation.apply(_this);\n" +
                                exchangeReturn;
            }

        } else if (!opIsBound && opHasParam) {
            var call = "dispatcher.callOperation(fqName, asMap(\"{InputName}\", asMap({InputName})));";
            if (!opHasReturn) {
                extendedInterface = "java.util.function.Consumer<{InputType}>";
                extendedMethod = "void accept({InputType} {InputName})";
                operationMethod = "void {OpName}({InputType} {InputName})";
                wrapperImpl =  call;
                exchangeFunctionImpl =
                        exchangeThis +
                                exchangeVariable + "operation.accept(' + exchangeInput + ');\n" +
                                exchangeReturn;
            } else {
                extendedInterface = "java.util.function.Function<{InputType}, {ReturnType}>";
                extendedMethod = "{ReturnType} apply({InputType} {InputName})";
                operationMethod = "{ReturnType} {OpName}({InputType} {InputName})";
                wrapperImpl =  opReturnTemplate.replaceAll("\\{Call\\}", call);
                exchangeFunctionImpl =
                        exchangeThis +
                                exchangeVariable + "operation.apply(' + exchangeInput + ');\n" +
                                exchangeReturn;
            }
        } else if (!opIsBound && !opHasParam) {
            var call = "dispatcher.callOperation(fqName, hu.blackbelt.judo.dao.api.Payload.empty());";
            if (!opHasReturn) {
                extendedInterface = "Runnable";
                extendedMethod = "void run()";
                operationMethod = "void {OpName}()";
                wrapperImpl = call;
                exchangeFunctionImpl = "operation.run();" +
                        exchangeReturn;
            } else {
                extendedInterface = "java.util.function.Supplier<{ReturnType}>";
                extendedMethod = "{ReturnType} get()";
                operationMethod = "{ReturnType} {OpName}()";
                wrapperImpl = opReturnTemplate.replaceAll("\\{Call\\}", call);
                exchangeFunctionImpl =
                        exchangeVariable + "operation.get();\n" +
                                exchangeReturn;
            }
        }
        map.put("operation", transferOperation.getName());
        map.put("packageName", dtoPackageName((TransferObjectType) transferOperation.eContainer()));

        map.put("extendedInterface", replacePlaceholders(extendedInterface, map));
        map.put("extendedMethod", replacePlaceholders(extendedMethod, map));
        map.put("wrapperImpl", replacePlaceholders(wrapperImpl, map));
        map.put("exchangeFunctionImpl", replacePlaceholders(exchangeFunctionImpl, map));
        map.put("operationMethod", replacePlaceholders(operationMethod, map));

        return map;
    }

    private static String replacePlaceholders(String input, Map<String, String> map) {
        String result = input;
        result = result.replaceAll("\\{InputName\\}", map.get("InputName"));
        result = result.replaceAll("\\{ReturnType\\}", map.get("ReturnType"));
        result = result.replaceAll("\\{ReturnTypeSingle\\}", map.get("ReturnTypeSingle"));
        result = result.replaceAll("\\{ReturnName\\}", map.get("ReturnName"));
        result = result.replaceAll("\\{ThisType\\}", map.get("ThisType"));
        result = result.replaceAll("\\{InputType\\}", map.get("InputType"));
        result = result.replaceAll("\\{InputTypeSingle\\}", map.get("InputTypeSingle"));
        result = result.replaceAll("\\{OpName\\}", map.get("operation"));
        return result;
    }

    public static Map<String, String> operationInfo(TransferOperation transferOperation) {
        try {
            return operationInfoCache.get(transferOperation);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
    public static String attributeFilterType(TransferAttribute transferAttribute) {
        if (transferAttribute.getDataType() instanceof NumericType ) {
            return "hu.blackbelt.judo.sdk.query.NumberFilter";
        } else if (transferAttribute.getDataType() instanceof StringType ) {
            return "hu.blackbelt.judo.sdk.query.StringFilter";
        } else if (transferAttribute.getDataType() instanceof BooleanType ) {
            return "hu.blackbelt.judo.sdk.query.BooleanFilter";
        } else if (transferAttribute.getDataType() instanceof DateType ) {
            return "hu.blackbelt.judo.sdk.query.DateFilter";
        } else if (transferAttribute.getDataType() instanceof TimestampType ) {
            return "hu.blackbelt.judo.sdk.query.TimestampFilter";
        } else if (transferAttribute.getDataType() instanceof TimeType ) {
            return "hu.blackbelt.judo.sdk.query.TimeFilter";
        } else if (transferAttribute.getDataType() instanceof EnumerationType ) {
            return "hu.blackbelt.judo.sdk.query.EnumerationFilter";
        } else {
            return null;
        }
    }

    public static Boolean hasFilterType(TransferAttribute transferAttribute) {
        return attributeFilterType(transferAttribute) != null;
    }

}
