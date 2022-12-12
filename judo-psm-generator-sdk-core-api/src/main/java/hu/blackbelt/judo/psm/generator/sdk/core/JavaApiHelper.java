package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.ValueResolver;
import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.measure.MeasuredType;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.Parameter;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.*;

import java.util.*;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.AttributeHelper.isParametrizedAttribute;
import static hu.blackbelt.judo.psm.generator.sdk.core.JavaNamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.ModelHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.RelationHelper.isRelationOptionalType;
import static hu.blackbelt.judo.psm.generator.sdk.core.RelationHelper.relationParameterType;
import static hu.blackbelt.judo.psm.generator.sdk.core.StaticDataHelper.staticDataParameterType;
import static hu.blackbelt.judo.psm.generator.sdk.core.StaticNavigationHelper.staticNavigationParameterType;
import static hu.blackbelt.judo.psm.generator.sdk.core.StaticNavigationHelper.staticNavigationTransferObjectType;

public class JavaApiHelper implements ValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof Model) {
            Model model = (Model) context;
            if ("allDaoTransferObjectType".equals(name)) {
                return allDaoTransferObjectType(model);
            } else if ("allTransferObjectType".equals(name)) {
                return allTransferObjectType(model);
            } else if ("allStaticNavigation".equals(name)) {
                return allStaticNavigation(model);
            } else if ("allStaticData".equals(name)) {
                return allStaticData(model);
            } else if ("allEnumType".equals(name)) {
                return allEnumType(model);
            }
        }
        if (context instanceof TransferObjectType) {
            TransferObjectType transferObjectType = (TransferObjectType) context;
            if ("daoName".equals(name)) {
                return daoName(transferObjectType);
            } else if ("daoFqName".equals(name)) {
                return daoFqName(transferObjectType);
            } else if ("queryCustomizerFqName".equals(name)) {
                return queryCustomizerFqName(transferObjectType);
            } else if ("queryCustomizerName".equals(name)) {
                return queryCustomizerName(transferObjectType);
//            } else if ("dtoPackageName".equals(name)) {
//                return dtoPackageName(transferObjectType);
            } else if ("queryCustomizerPackageName".equals(name)) {
                return queryCustomizerPackageName(transferObjectType);
            } else if ("className".equals(name)) {
                return className(transferObjectType);
            }
        }
        if (context instanceof StaticNavigation) {
            StaticNavigation staticNavigation = (StaticNavigation) context;
            if ("staticQueryNavigationName".equals(name)) {
                return staticQueryNavigationName(staticNavigation);
            } else if ("staticQueryNavigationFqName".equals(name)) {
                return staticQueryNavigationFqName(staticNavigation);
            } else if ("staticQueryNavigationPackageName".equals(name)) {
                return staticQueryNavigationPackageName(staticNavigation);
            } else if ("staticQueryNavigationQueryCustomizerName".equals(name)) {
                return staticQueryNavigationQueryCustomizerName(staticNavigation);
            } else if ("staticQueryNavigationQueryCustomizerFqName".equals(name)) {
                return staticQueryNavigationQueryCustomizerFqName(staticNavigation);
            } else if ("staticQueryNavigationQueryCustomizerPackageName".equals(name)) {
                return staticQueryNavigationQueryCustomizerPackageName(staticNavigation);
            } else if ("staticQueryNavigationTargetTypeName".equals(name)) {
                return staticQueryNavigationTargetTypeName(staticNavigation);
            } else if ("staticQueryNavigationTargetTypeFqName".equals(name)) {
                return staticQueryNavigationTargetTypeFqName(staticNavigation);
            } else if ("staticQueryNavigationParameterTypeName".equals(name)) {
                return staticQueryNavigationParameterTypeName(staticNavigation);
            } else if ("staticQueryNavigationParameterTypeFqName".equals(name)) {
                return staticQueryNavigationParameterTypeFqName(staticNavigation);
            }
        }
        if (context instanceof StaticData) {
            StaticData staticData = (StaticData) context;
            if ("staticQueryDataName".equals(name)) {
                return staticQueryDataName(staticData);
            } else if ("staticQueryDataFqName".equals(name)) {
                return staticQueryDataFqName(staticData);
            } else if ("staticQueryDataPackageName".equals(name)) {
                return staticQueryDataPackageName(staticData);
            }
        }
        if (context instanceof TransferObjectRelation) {
            TransferObjectRelation transferObjectRelation = (TransferObjectRelation) context;
            if ("relationQueryCustomizerName".equals(name)) {
                return relationQueryCustomizerName(transferObjectRelation);
            } else if ("relationQueryCustomizerFqName".equals(name)) {
                return relationQueryCustomizerFqName(transferObjectRelation);
            } else if ("relationQueryCustomizerPackageName".equals(name)) {
                return relationQueryCustomizerPackageName(transferObjectRelation);
            } else if ("relationTargetBareTypeDefinition".equals(name)) {
                return relationTargetBareTypeDefinition(transferObjectRelation);
            } else if ("relationTargetTypeDefinition".equals(name)) {
                return relationTargetTypeDefinition(transferObjectRelation);
            } else if ("relationParameterTypeFqName".equals(name)) {
                return relationParameterTypeFqName(transferObjectRelation);
            }
        }
        if (context instanceof EnumerationType) {
            EnumerationType enumerationType = (EnumerationType) context;
            if ("enumName".equals(name)) {
                return enumName(enumerationType);
            } else if ("enumPackageName".equals(name)) {
                return enumPackageName(enumerationType);
            } else if ("enumFqName".equals(name)) {
                return enumFqName(enumerationType);
            }
        }
        if (context instanceof TransferAttribute) {
            TransferAttribute transferAttribute = (TransferAttribute) context;
            if ("attributeFilterTypeName".equals(name)) {
                return attributeFilterTypeName(transferAttribute);
            } else if ("attributeParameterTypeName".equals(name)) {
                return attributeParameterTypeName(transferAttribute);
            } else if ("attributeTargetTypeDefinition".equals(name)) {
                return attributeTargetTypeDefinition(transferAttribute);
            }
        }
        if (context instanceof Primitive) {
            Primitive primitive = (Primitive) context;
            if ("primitiveDataTypeDefinition".equals(name)) {
                return primitiveDataTypeDefinition(primitive);
            }
        }
        if (context instanceof NamespaceElement) {
            NamespaceElement namespaceElement = (NamespaceElement) context;
            if ("namespaceElementApiFqPath".equals(name)) {
                return namespaceElementApiFqPath(namespaceElement);
            }
        }
        if (context instanceof NamedElement) {
            NamedElement namedElement = (NamedElement) context;
            if ("namedElementApiPackageName".equals(name)) {
                return namedElementApiPackageName(namedElement);
            } else if ("namedElementApiParentPath".equals(name)) {
                return namedElementApiParentPath(namedElement);
            } else if ("namedElementFqName".equals(name)) {
                return namedElementFqName(namedElement);
            } else if ("modelFqName".equals(name)) {
                return modelFqName(namedElement);
            } else if ("namedElementApiFqName".equals(name)) {
                return namedElementApiFqName(namedElement);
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

    public static String namedElementApiFqName(NamedElement namedElement) {
        return apiPackageName() + namedElementPackageName(namedElement) + "." + StringUtils.capitalize(safeName(namedElementOriginalName(namedElement)));
    }

    public static String namedElementApiParentPath(NamedElement namedElement) {
        return apiPackageName().replaceAll("\\.", "/" ) + namedElementParentPath(namedElement);
    }

    public static List<TransferObjectType> allDaoTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isDao)
                .collect(Collectors.toList());
    }


    public static String daoName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName() + "Dao"));
    }

    public static String staticQueryNavigationName(StaticNavigation staticNavigation) {
        return StringUtils.capitalize(safeName(staticNavigation.getName() + "Dao"));
    }

    public static String staticQueryDataName(StaticData staticData) {
        return StringUtils.capitalize(safeName(staticData.getName() + "Dao"));
    }

    public static String daoFqName(TransferObjectType transferObjectType) {
        return namedElementApiPackageName(transferObjectType) + "." + daoName(transferObjectType);
    }

    public static String staticQueryNavigationFqName(StaticNavigation staticNavigation) {
        return staticQueryNavigationPackageName(staticNavigation) + "." + StringUtils.capitalize(safeName(staticNavigation.getName()) + "Dao");
    }

    public static String staticQueryDataFqName(StaticData staticData) {
        return staticQueryDataPackageName(staticData) + "." + StringUtils.capitalize(safeName(staticData.getName() + "Dao"));
    }

    public static String relationQueryCustomizerName(TransferObjectRelation transferObjectRelation) {
        return StringUtils.capitalize(((TransferObjectType) transferObjectRelation.eContainer()).getName())
                + "Relation" + StringUtils.capitalize(safeName(transferObjectRelation.getName()) + "QueryCustomizer");
    }

    public static String staticQueryNavigationQueryCustomizerName(StaticNavigation staticNavigation) {
        return StringUtils.capitalize(staticNavigationTransferObjectType(staticNavigation).getName())
                + "Query" + StringUtils.capitalize(safeName(staticNavigation.getName()) + "QueryCustomizer");
    }

    public static String namedElementFqName(NamedElement namedElement) {
        return namedElementPackageName(namedElement) + "." + safeName(namedElement.getName());
    }

    public static String relationQueryCustomizerFqName(TransferObjectRelation transferObjectRelation) {
        return relationQueryCustomizerPackageName(transferObjectRelation)
                + "." + relationQueryCustomizerName(transferObjectRelation);
    }

    public static String staticQueryNavigationQueryCustomizerFqName(StaticNavigation staticNavigation) {
        return staticQueryNavigationQueryCustomizerPackageName(staticNavigation)
                + "." + staticQueryNavigationQueryCustomizerName(staticNavigation);
    }

    public static String queryCustomizerFqName(TransferObjectType transferObjectType) {
        return queryCustomizerPackageName(transferObjectType)
                + "." + queryCustomizerName(transferObjectType);
    }

    public static String enumName(EnumerationType enumerationType) {
        return safeName(enumerationType.getName());
    }


    public static String staticQueryNavigationPackageName(StaticNavigation staticNavigation) {
        return apiPackageName() + namedElementPackageName(staticNavigation);
    }

    public static String staticQueryDataPackageName(StaticData staticData) {
        return apiPackageName() + namedElementPackageName(staticData);
    }

//    public static String dtoPackageName(NamedElement transferObjectType) {
//        return apiPackageName() + namedElementPackageName(transferObjectType);
//    }

    public static String queryCustomizerPackageName(TransferObjectType transferObjectType) {
        return apiPackageName() + namedElementPackageName(transferObjectType);
    }

    public static String relationQueryCustomizerPackageName(TransferObjectRelation transferObjectRelation) {
        return apiPackageName() + namedElementPackageName((NamedElement) transferObjectRelation.eContainer());
    }

    public static String staticQueryNavigationQueryCustomizerPackageName(StaticNavigation staticNavigation) {
        return apiPackageName() + namedElementPackageName(staticNavigation);
    }

    public static String relationTargetBareTypeDefinition(TransferObjectRelation transferObjectRelation) {
        return namedElementApiFqName(transferObjectRelation.getTarget());
    }

    public static String relationTargetTypeDefinition(TransferObjectRelation transferObjectRelation) {
        String relatedType = relationTargetBareTypeDefinition(transferObjectRelation);
        if (transferObjectRelation.isCollection()) {
            relatedType = "java.util.List<" + relatedType + ">";
        } else if (isRelationOptionalType(transferObjectRelation)) {
            relatedType = "java.util.Optional<" + relatedType + ">";
        }
        return relatedType;
    }

    public static String attributeFilterTypeName(TransferAttribute transferAttribute) {
        if (transferAttribute.getDataType() instanceof NumericType) {
            return "hu.blackbelt.judo.sdk.query.NumberFilter";
        } else if (transferAttribute.getDataType() instanceof StringType) {
            return "hu.blackbelt.judo.sdk.query.StringFilter";
        } else if (transferAttribute.getDataType() instanceof BooleanType) {
            return "hu.blackbelt.judo.sdk.query.BooleanFilter";
        } else if (transferAttribute.getDataType() instanceof DateType) {
            return "hu.blackbelt.judo.sdk.query.DateFilter";
        } else if (transferAttribute.getDataType() instanceof TimestampType) {
            return "hu.blackbelt.judo.sdk.query.TimestampFilter";
        } else if (transferAttribute.getDataType() instanceof TimeType ) {
            return "hu.blackbelt.judo.sdk.query.TimeFilter";
        } else if (transferAttribute.getDataType() instanceof EnumerationType ) {
            return "hu.blackbelt.judo.sdk.query.EnumerationFilter";
        } else {
            return null;
        }
    }

    public static String enumPackageName(EnumerationType enumerationType) {
        return apiPackageName() + namedElementPackageName(enumerationType);
    }

    public static String enumFqName(EnumerationType enumerationType) {
        return enumPackageName(enumerationType) + "." + safeName(enumerationType.getName());
    }

    public static String primitiveDataTypeDefinition(Primitive dataType) {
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

    public static String modelFqName(NamedElement namedElement) {
        return fqName((Namespace) namedElement.eContainer(), ".", false) +
                '.' + safeName(namedElement.getName().toLowerCase());
    }

    public static String packageNameToPath(String packageName) {
        return packageName.replaceAll("\\.", "/");
    }

    public static String className(TransferObjectType transferObjectType) {
        String name = namedElementOriginalName(transferObjectType);
        Optional<Annotation> parameterObject = transferObjectType.getAnnotations().stream()
                .filter(a -> a.getName().equals("ParameterObject")).findFirst();
        if (parameterObject.isPresent()) {
            name = name + "Parameter";
        }

        return StringUtils.capitalize(safeName(name));
    }

    public static String attributeParameterTypeName(TransferAttribute transferAttribute) {
        if (isParametrizedAttribute(transferAttribute)) {
            TransferObjectType parameterType = ((PrimitiveAccessor) transferAttribute.getBinding())
                    .getGetterExpression().getParameterType();
            return namedElementFqName(parameterType);
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) transferAttribute.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false) + "."
                    + PsmUtils.NAMESPACE_SEPARATOR + transferAttribute.getName());
        }
    }

    public static String attributeTargetTypeDefinition(TransferAttribute transferAttribute) {
        return primitiveDataTypeDefinition(transferAttribute.getDataType());
    }

    public static String queryCustomizerName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()) + "QueryCustomizer");
    }

    public static String staticQueryNavigationTargetTypeName(StaticNavigation staticNavigation) {
        return StringUtils.capitalize(staticNavigationTransferObjectType(staticNavigation).getName());
    }

    public static String staticQueryNavigationTargetTypeFqName(StaticNavigation staticNavigation) {
        return namedElementApiFqName(staticNavigationTransferObjectType(staticNavigation));
    }

    public static String staticQueryNavigationParameterTypeName(StaticNavigation staticNavigation) {
        return StringUtils.capitalize(staticNavigationParameterType(staticNavigation).getName()) + "Parameter";
    }

    public static String staticQueryNavigationParameterTypeFqName(StaticNavigation staticNavigation) {
        return namedElementApiFqName(staticNavigationParameterType(staticNavigation)) + "Parameter";
    }

    public static String staticQueryDataParameterTypeFqName(StaticData staticData) {
        return namedElementApiFqName(staticDataParameterType(staticData)) + "Parameter";
    }

    public static String relationParameterTypeFqName(TransferObjectRelation transferObjectRelation) {
        return namedElementApiFqName(relationParameterType(transferObjectRelation)) + "Parameter";
    }

    public static String exceptionClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Exception";
    }

    public static String exceptionClassFqName(TransferObjectType transferObjectType) {
        return namedElementApiFqName(transferObjectType) + "Exception";
    }

    public static String maskClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Mask";
    }

    public static String maskClassFqName(TransferObjectType transferObjectType) {
        return namedElementApiFqName(transferObjectType) + "Mask";
    }

    public static String builderClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Builder";
    }

    public static String builderClassFqName(TransferObjectType transferObjectType) {
        return namedElementApiFqName(transferObjectType) + "Builder";
    }


    public static String attributeClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Attribute";
    }

    public static String attributeClassFqName(TransferObjectType transferObjectType) {
        return namedElementApiFqName(transferObjectType) + "Attribute";
    }

    public static String referenceClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Reference";
    }

    public static String referenceClassFqName(TransferObjectType transferObjectType) {
        return namedElementApiFqName(transferObjectType) + "Reference";
    }

    public static String operationClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Operation";
    }

    public static String operationClassFqName(TransferObjectType transferObjectType) {
        return namedElementApiFqName(transferObjectType) + "Operation";
    }

    public static String initializerClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Initializer";
    }

    public static String initializerClassFqName(TransferObjectType transferObjectType) {
        return namedElementApiFqName(transferObjectType) + "Initializer";
    }

}
