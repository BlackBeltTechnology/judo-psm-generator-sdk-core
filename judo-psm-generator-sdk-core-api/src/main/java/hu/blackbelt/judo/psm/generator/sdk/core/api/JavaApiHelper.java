package hu.blackbelt.judo.psm.generator.sdk.core.api;

/*-
 * #%L
 * JUDO PSM Generator SDK Core API
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.measure.MeasuredType;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.*;

import java.util.*;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.AttributeHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ModelHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ObjectTypeHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.RelationHelper.isRelationOptionalType;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.RelationHelper.relationParameterType;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.StaticDataHelper.staticDataParameterType;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.StaticNavigationHelper.staticNavigationParameterType;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.StaticNavigationHelper.staticNavigationTargetTransferObjectType;

@TemplateHelper
public class JavaApiHelper extends StaticMethodValueResolver {

    final static long MAP_INITIAL_CAPACITY = 7;
    final static long IDENTIFIER_MEMBER = 3;

    public static String namespaceElementApiFqPath(NamespaceElement namespaceElement) {
        return ((StoredVariableHelper.getApiPrefixLocal().equals("")
                    ? ""
                    : StoredVariableHelper.getApiPrefixLocal() + ".")).replaceAll(".", "/")
                + fqName(namespaceElement.getNamespace(), "/", true);
    }

    public static String apiPackageName() {
        return (StoredVariableHelper.getApiPrefixLocal().equals("")
                ? ""
                : StoredVariableHelper.getApiPrefixLocal() + ".");
    }

    public static String namedElementApiPackageName(NamedElement namedElement) {
        return apiPackageName() + namedElementPackageName(namedElement);
    }

    public static String namedElementApiFqName(NamedElement namedElement) {
        return apiPackageName() + namedElementPackageName(namedElement) +
                "." + safeNamedElementOriginalNameForClassNames(namedElement);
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
        return StringUtils.capitalize(staticNavigationTargetTransferObjectType(staticNavigation).getName())
                + "Query" + StringUtils.capitalize(safeName(staticNavigation.getName()) + "QueryCustomizer");
    }

    public static String staticQueryNavigationType(StaticNavigation staticNavigation) {
        if (staticNavigation.isCollection()) {
            return staticQueryNavigationQueryCustomizerName(staticNavigation);
        } else {
            String type = namedElementApiFqName(staticNavigationTargetTransferObjectType(staticNavigation));
            if (staticNavigation.isRequired()) {
                return type;
            } else {
                return "java.util.Optional<" + type + ">";
            }
        }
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

    public static String staticQueryNavigationFqType(StaticNavigation staticNavigation) {
        if (staticNavigation.isCollection()) {
            return staticQueryNavigationQueryCustomizerFqName(staticNavigation);
        } else {
            String type = namedElementApiFqName(staticNavigationTargetTransferObjectType(staticNavigation));
            if (staticNavigation.isRequired()) {
                return type;
            } else {
                return "java.util.Optional<" + type + ">";
            }
        }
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

    public static String relationTargetForCreateTypeDefinition(TransferObjectRelation transferObjectRelation) {
        String relatedType = forCreateFqName(transferObjectRelation.getTarget());
        if (transferObjectRelation.isCollection()) {
            relatedType = "java.util.List<" + relatedType + ">";
        } else if (isRelationOptionalType(transferObjectRelation)) {
            relatedType = "java.util.Optional<" + relatedType + ">";
        }
        return relatedType;
    }

    public static String relationTargetForCreateBareTypeDefinition(TransferObjectRelation transferObjectRelation) {
        return forCreateFqName(transferObjectRelation.getTarget());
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

    public static Boolean isEnum(DataType dataType) {
        return dataType instanceof EnumerationType;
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
            return "java.time.LocalDateTime";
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
        String name = safeNamedElementOriginalNameForClassNames(transferObjectType);
        Optional<Annotation> parameterObject = transferObjectType.getAnnotations().stream()
                .filter(a -> a.getName().equals("ParameterObject")).findFirst();
        if (parameterObject.isPresent()) {
            name = name + "Parameter";
        }

        return StringUtils.capitalize(safeName(name));
    }

    public static String classFqName(TransferObjectType transferObjectType) {
        String name = namedElementApiFqName(transferObjectType);
        Optional<Annotation> parameterObject = transferObjectType.getAnnotations().stream()
                .filter(a -> a.getName().equals("ParameterObject")).findFirst();
        if (parameterObject.isPresent()) {
            name = name + "Parameter";
        }

        return safeName(name);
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

    public static String attributeTargetBareTypeDefinition(TransferAttribute transferAttribute) {
        return primitiveDataTypeDefinition(transferAttribute.getDataType());
    }

    public static boolean attributeTargetBareTypeIsString(TransferAttribute transferAttribute) {
        return primitiveDataTypeDefinition(transferAttribute.getDataType()).equals("java.lang.String");
    }

    public static String attributeTargetTypeDefinition(TransferAttribute transferAttribute) {
        String relatedType = attributeTargetBareTypeDefinition(transferAttribute);
        if (isOptionalAttribute(transferAttribute)) {
            relatedType = "java.util.Optional<" + relatedType + ">";
        }
        return relatedType;
    }

    public static Long optimizedHashMapInitNumberForDto(TransferObjectType transferObjectType) {
        long number = MAP_INITIAL_CAPACITY;
        if (isMapped(transferObjectType)) {
            number += IDENTIFIER_MEMBER;
        }
        number += allAttributes(transferObjectType).stream().filter(a -> !isQueryOrDefaultValueAttribute(a)).count();
        number += allEmbeddedMappedRelation(transferObjectType).size();
        number += allEmbeddedTransientRelation(transferObjectType).size();

        return number;
    }

    public static Long optimizedHashMapInitNumberForCreate(TransferObjectType transferObjectType) {
        long number = MAP_INITIAL_CAPACITY;
        if (isMapped(transferObjectType)) {
            number += IDENTIFIER_MEMBER;
        }
        number += allAttributes(transferObjectType).stream().filter(a -> !isQueryOrDefaultValueAttribute(a)).count();
        number += allRelations(transferObjectType).size();
        return number;
    }

    public static String queryCustomizerName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()) + "QueryCustomizer");
    }

    public static String staticQueryNavigationTargetTypeName(StaticNavigation staticNavigation) {
        return StringUtils.capitalize(className(staticNavigationTargetTransferObjectType(staticNavigation)));
    }

    public static String staticQueryNavigationTargetTypeFqName(StaticNavigation staticNavigation) {
        return namedElementApiPackageName(staticNavigationTargetTransferObjectType(staticNavigation)) + "." +
                staticQueryNavigationTargetTypeName(staticNavigation);
    }

    public static String staticQueryNavigationParameterTypeName(StaticNavigation staticNavigation) {
        return className(staticNavigationParameterType(staticNavigation));
    }

    public static String staticQueryNavigationParameterTypeFqName(StaticNavigation staticNavigation) {
        return namedElementApiPackageName((NamedElement) staticNavigationParameterType(staticNavigation)) + "." +
                staticQueryNavigationParameterTypeName(staticNavigation);
    }

    public static String staticQueryDataParameterTypeName(StaticData staticData) {
        return className(staticDataParameterType(staticData));
    }

    public static String staticQueryDataParameterTypeFqName(StaticData staticData) {
        return namedElementApiPackageName(staticDataParameterType(staticData)) + "." +
                className(staticDataParameterType(staticData));
    }

    public static String relationParameterTypeName(TransferObjectRelation transferObjectRelation) {
        return className(relationParameterType(transferObjectRelation));
    }

    public static String relationParameterTypeFqName(TransferObjectRelation transferObjectRelation) {
        return namedElementApiPackageName((NamedElement) relationParameterType(transferObjectRelation)) + "." +
                className(relationParameterType(transferObjectRelation));
    }

    public static String exceptionClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Exception";
    }

    public static String exceptionClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Exception";
    }

    public static String maskClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Mask";
    }

    public static String maskClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Mask";
    }

    public static String builderClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Builder";
    }

    public static String builderClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Builder";
    }

    public static String identifierClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Identifier";
    }

    public static String identifierClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Identifier";
    }

    public static String attributeClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Attribute";
    }

    public static String attributeClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Attribute";
    }

    public static String referenceClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Reference";
    }

    public static String referenceClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Reference";
    }

    public static String operationClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Operation";
    }

    public static String operationClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Operation";
    }

    public static String initializerClassName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "Initializer";
    }

    public static String initializerClassFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "Initializer";
    }

    public static String forCreateName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "ForCreate";
    }

    public static String forCreateFqName(TransferObjectType transferObjectType) {
        return classFqName(transferObjectType) + "ForCreate";
    }

    public static String builderForCreateName(TransferObjectType transferObjectType) {
        return className(transferObjectType) + "ForCreateBuilder";
    }

    public static String orderEnumFqName(Namespace namespace) {
        return orderEnumPackage(namespace) + "." + "Order";
    }

    public static String orderEnumPath(Namespace namespace) {
        return apiPackageName().replaceAll("\\.","/") + fqName(namespace, "/", true) + "/" + safeName(namespace.getName()).toLowerCase();
    }

    public static String orderEnumPackage(Namespace namespace) {
        return apiPackageName() + fqName(namespace, ".", true) + "." + safeName(namespace.getName()).toLowerCase();
    }




}
