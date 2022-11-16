package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.ValueResolver;
import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.AttributeHelper.allAttribute;
import static hu.blackbelt.judo.psm.generator.sdk.core.RelationHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.TransferObjectTypeHelper.*;

public class PsmSdkValueResolver implements ValueResolver {
    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof String) {
            if ("firstToUpperCase".equals(name)) {
                return StringUtils.capitalize((String) context);
            } else if ("firstToLowerCase".equals(name)) {
                return StringUtils.uncapitalize((String) context);
            } else if ("lower".equals(name)) {
                return StringUtils.lowerCase((String) context);
            } else if ("upper".equals(name)) {
                return StringUtils.upperCase((String) context);
            } else if ("camelCaseToSnakeCase".equals(name)) {
                return StringHelper.camelCaseToSnakeCase((String) context);
            } else if ("decorateWithAsterisks".equals(name)) {
                return StringHelper.decorateWithAsterisks((String) context);
            }
        }
        if (context instanceof Model) {
            Model model = (Model) context;
            if ("getAllMappedTransferObjectType".equals(name)) {
                return allMappedTransferObjectType(model);
            } else if ("getAllUnmappedTransferObjectType".equals(name)) {
                return PsmModelHelper.allUnmappedTransferObjectType(model);
            } else if ("allTransferRelationForQuery".equals(name)) {
                return PsmModelHelper.allTransferRelationForQuery(model);
            }
        } else if (context instanceof TransferObjectType) {
            TransferObjectType transferObjectType = (TransferObjectType) context;
            if ("isAbstract".equals(name)) {
                return context instanceof MappedTransferObjectType && ((MappedTransferObjectType) context).isAbstract();
            } else if ("singleRelations".equals(name)) {
                return transferObjectType.getRelations().stream().filter(r -> !r.isCollection()).collect(Collectors.toList());
            } else if ("multiRelations".equals(name)) {
                return transferObjectType.getRelations().stream().filter(r -> r.isCollection()).collect(Collectors.toList());
            } else if ("isMapped".equals(name)) {
                return isMapped(transferObjectType);
            } else if ("embeddedRelations".equals(name)) {
                return allEmbeddedRelation(transferObjectType);
            } else if ("allEmbeddedMappedRelation".equals(name)) {
                return allEmbeddedMappedRelation(transferObjectType);
            } else if ("attributes".equals(name)) {
                return allAttribute(transferObjectType);
            } else if ("transferRelationsForQuery".equals(name)) {
                return transferRelationsForQuery(transferObjectType);
            } else if ("allOperations".equals(name)) {
                return allOperations(transferObjectType);
            } else if ("className".equals(name)) {
                return TransferObjectTypeHelper.className(transferObjectType);
            } else if ("dtoPackageName".equals(name)) {
                return PsmModelHelper.dtoPackageName(transferObjectType);
            } else if ("hasOperation".equals(name)) {
                return TransferObjectTypeHelper.hasOperation(transferObjectType);
            }
        } else if (context instanceof TransferObjectRelation) {
            TransferObjectRelation transferObjectRelation = (TransferObjectRelation) context;
            if ("isCreateAllowed".equals(name)) {
                return isCreateAllowed(transferObjectRelation);
            } else if ("isAddAllowed".equals(name)) {
                return isAddAllowed(transferObjectRelation);
            } else if ("isSetAllowed".equals(name)) {
                return isSetAllowed(transferObjectRelation);
            } else if ("isRemoveAllowed".equals(name)) {
                return isRemoveAllowed(transferObjectRelation);
            } else if ("isUnsetAllowed".equals(name)) {
                return isUnsetAllowed(transferObjectRelation);
            } else if ("isEmbedded".equals(name)) {
                return transferObjectRelation.isEmbedded();
            } else if ("isParametrized".equals(name)) {
                return isParametrizedRelation(transferObjectRelation);
            } else if ("container".equals(name)) {
                return transferObjectRelation.eContainer();
            } else if ("isParameterTypeEmpty".equals(name)) {
                return PsmModelHelper.isParameterTypeEmpty(transferObjectRelation);
            } else if ("relationParameterType".equals(name)) {
                return PsmModelHelper.relationParameterType(transferObjectRelation);
            }
            // relationTargetBareType
            // relationTargetType
            // isDerived
        } else if (context instanceof TransferAttribute) {
            // attributeTargetType
            TransferAttribute transferAttribute = (TransferAttribute) context;
            if ("container".equals(name)) {
                return transferAttribute.eContainer();
            } else if ("hasFilterType".equals(name)) {
                return AttributeHelper.hasFilterType(transferAttribute);
            }
        } else if (context instanceof TransferOperation) {
            TransferOperation transferOperation = (TransferOperation) context;
            if ("isCreateAllowed".equals(name)) {
                return OperationHelper.hasReuturn(transferOperation);
            } else if ("isBound".equals(name)) {
                return OperationHelper.isBoundOperation(transferOperation);
            } else if ("hasParam".equals(name)) {
                return OperationHelper.hasParam(transferOperation);
            } else if ("hasReturn".equals(name)) {
                return OperationHelper.hasReuturn(transferOperation);
            } else if ("operationInfo".equals(name)) {
                return OperationHelper.operationInfo(transferOperation);
            }
        } else if (context instanceof StaticNavigation) {
            StaticNavigation staticNavigation = (StaticNavigation) context;
            if ("hasParam".equals(name)) {
                return PsmModelHelper.isParametrizedStaticNavigation(staticNavigation);
            } else if ("staticNavigationTransferObjectType".equals(name)) {
                return PsmModelHelper.staticNavigationTransferObjectType(staticNavigation);
            } else if ("staticNavigationParameterType".equals(name)) {
                return PsmModelHelper.staticNavigationParameterType(staticNavigation);
            }
        } else if (context instanceof StaticData) {
            StaticData staticData = (StaticData) context;
            if ("hasParam".equals(name)) {
                return PsmModelHelper.isParametrizedStaticData(staticData);
            } else if ("staticDataPrimitiveType".equals(name)) {
                return PsmModelHelper.staticDataType(staticData);
            } else if ("staticDataParameterType".equals(name)) {
                return PsmModelHelper.staticDataParameterType(staticData);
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
}
