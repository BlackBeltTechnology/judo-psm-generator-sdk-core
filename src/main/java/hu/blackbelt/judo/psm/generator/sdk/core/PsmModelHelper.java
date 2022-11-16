package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.Relation;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.derived.ReferenceAccessor;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.measure.MeasuredType;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.*;
import hu.blackbelt.judo.meta.psm.support.PsmModelResourceSupport;
import hu.blackbelt.judo.meta.psm.type.*;
import lombok.extern.java.Log;
import org.eclipse.emf.ecore.EObject;

import java.util.*;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.ApiHelper.apiPackageName;
import static hu.blackbelt.judo.psm.generator.sdk.core.ApiHelper.namedElementApiPackageName;
import static hu.blackbelt.judo.psm.generator.sdk.core.NamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.QueryCustomizerHelper.queryCustomizerName;
import static hu.blackbelt.judo.psm.generator.sdk.core.RelationHelper.isDerived;
import static hu.blackbelt.judo.psm.generator.sdk.core.RelationHelper.isParametrizedRelation;
import static hu.blackbelt.judo.psm.generator.sdk.core.TransferObjectTypeHelper.*;


@Log
public class PsmModelHelper {


    public synchronized static PsmModelResourceSupport modelWrapper(Model model) {
        PsmModelResourceSupport modelWrapper = PsmModelResourceSupport.psmModelResourceSupportBuilder()
                .resourceSet(model.eResource().getResourceSet()).uri(model.eResource().getURI())
                .build();
        return modelWrapper;
    }


//    public static String safeFqPath(NamespaceElement namespaceElement) {
//        return namespaceElementFqName(namespaceElement).replaceAll(PsmUtils.NAMESPACE_SEPARATOR, "/");
//    }

    public static <T> T getSpecifiedContainer(EObject object, Class<T> clazz) {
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


    public static List<StaticNavigation> allStaticNavigation(Model model) {
        return modelWrapper(model).getStreamOfPsmDerivedStaticNavigation()
                .collect(Collectors.toList());
    }

    public static List<StaticData> allStaticData(Model model) {
        return modelWrapper(model).getStreamOfPsmDerivedStaticData()
                .collect(Collectors.toList());
    }


//    public static String safeFqName(final § namespace) {
//        if (namespace instanceof Model) {
//            return namespace.getName();
//        } else if (namespace instanceof Package) {
//            final Optional<Namespace> containerNamespace = PsmUtils.getNamespaceOfPackage((Package) namespace);
//            if (containerNamespace.isPresent()) {
//                return safeFqName(containerNamespace.get()) + PsmUtils.NAMESPACE_SEPARATOR + namespace.getName();
//            } else {
//                // relative path is returned
//                return PsmUtils.NAMESPACE_SEPARATOR + safeName(namespace.getName());
//            }
//        } else {
//            throw new IllegalArgumentException("Invalid namespace");
//        }
 //   }

    public static String daoName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName() + "Dao"));
    }

    public static String staticQueryNavigationName(StaticNavigation transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName() + "Dao"));
    }


    public static String staticQueryDataName(StaticData transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName() + "Dao"));
    }

    public static String daoFqName(TransferObjectType transferObjectType) {
        return namedElementApiPackageName(transferObjectType) + "." + safeName(transferObjectType.getName() + "Dao");
    }

    public static String staticQueryNavigationFqName(StaticNavigation staticNavigation) {
        return staticQueryNavigationPackageName(staticNavigation) + "." + safeName(staticNavigation.getName() + "Query");
    }

    public static String staticQueryDataFqName(StaticData staticData) {
        return staticQueryDataPackageName(staticData) + "." + safeName(staticData.getName() + "Query");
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


    public static TransferObjectType staticNavigationTransferObjectType(StaticNavigation staticNavigation) {
        Model model = getSpecifiedContainer(staticNavigation, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceMappedTransferObjectType()
                .filter(o -> o.getEntityType() == staticNavigation.getTarget())
                .findAny().orElseThrow(() -> new IllegalArgumentException("Could not find TransferObjectType for " + staticNavigation.getName()));
    }

    public static DataType staticDataType(StaticData staticData) {
        return staticData.getDataType();
    }

    public static String staticQueryNavigationPackageName(StaticNavigation staticNavigation) {
        return apiPackageName() + namedElementPackageName(staticNavigation);
    }

    public static String staticQueryDataPackageName(StaticData staticData) {
        return apiPackageName() + namedElementPackageName(staticData);
    }

    public static String dtoPackageName(TransferObjectType transferObjectType) {
        return apiPackageName() + namedElementPackageName(transferObjectType);
    }

    public static String enumPackageName(EnumerationType enumerationType) {
        return apiPackageName() + namedElementPackageName(enumerationType);
    }

    public static String queryCustomizerPackageName(TransferObjectType transferObjectType) {
        return apiPackageName() + namedElementPackageName(transferObjectType);
    }

    public static String relationQueryCustomizerPackageName(TransferObjectRelation transferObjectRelation) {
        return apiPackageName() + namedElementPackageName((NamedElement) transferObjectRelation.eContainer());
    }

    public static String documentation(NamedElement namedElement) {
        return namedElement.getDocumentation();
    }

    public static String modelFqName(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), ".", false) +
                '.' + safeName(namedElement.getName().toLowerCase());
    }

    public static String packageNameToPath(String packageName) {
        return packageName.replaceAll("\\.", "/");
    }

    public static Boolean hasDocumentation(NamespaceElement namespaceElement) {
        return namespaceElement.getDocumentation() != null &&
                namespaceElement.getDocumentation().trim().length() > 0;
    }

    public static String relationTargetBareType(TransferObjectRelation transferObjectRelation) {
        return dtoFqName(transferObjectRelation.getTarget());
    }


    public static String relationTargetType(TransferObjectRelation transferObjectRelation) {
        String relatedType = relationTargetBareType(transferObjectRelation);
        if (transferObjectRelation.isCollection()) {
            relatedType = "java.util.List<" + relatedType + ">";
        } else if (StoredVariableHelper.isGenerateOptionalTypes() &&  !transferObjectRelation.isRequired()) {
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
                    + fqName(((TransferObjectType) transferObjectRelation.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + transferObjectRelation.getName());
        }
    }

    public static TransferObjectType relationParameterType(TransferObjectRelation transferObjectRelation) {
        if (isParametrizedRelation(transferObjectRelation)) {
            TransferObjectType parameterType = ((ReferenceAccessor) transferObjectRelation.getBinding())
                    .getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) transferObjectRelation.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + transferObjectRelation.getName());
        }
    }

    public static TransferObjectType staticNavigationParameterType(StaticNavigation staticNavigation) {
        if (isParametrizedStaticNavigation(staticNavigation)) {
            TransferObjectType parameterType = staticNavigation.getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) staticNavigation.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + staticNavigation.getName());
        }
    }

    public static TransferObjectType staticDataParameterType(StaticData staticData) {
        if (isParametrizedStaticData(staticData)) {
            TransferObjectType parameterType = staticData.getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) staticData.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + staticData.getName());
        }
    }
}
