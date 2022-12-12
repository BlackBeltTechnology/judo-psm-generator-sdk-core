package hu.blackbelt.judo.psm.generator.sdk.core.api;

import com.github.jknack.handlebars.ValueResolver;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.Relation;
import hu.blackbelt.judo.meta.psm.derived.ReferenceAccessor;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import java.util.*;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.fqName;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ObjectTypeHelper.isMapped;

public class RelationHelper implements ValueResolver {


    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof TransferObjectRelation) {
            TransferObjectRelation transferObjectRelation = (TransferObjectRelation) context;
            if ("container".equals(name)) {
                return transferObjectRelation.eContainer();
            } else if ("associationEnd".equals(name)) {
                return associationEnd(transferObjectRelation);
            } else if ("opposite".equals(name)) {
                return opposite(transferObjectRelation);
            } else if ("isCreateAllowed".equals(name)) {
                return isCreateAllowed(transferObjectRelation);
            } else if ("isSetAllowed".equals(name)) {
                return isSetAllowed(transferObjectRelation);
            } else if ("isUnsetAllowed".equals(name)) {
                return isUnsetAllowed(transferObjectRelation);
            } else if ("isAddAllowed".equals(name)) {
                return isAddAllowed(transferObjectRelation);
            } else if ("isRemoveAllowed".equals(name)) {
                return isRemoveAllowed(transferObjectRelation);
            } else if ("isDerived".equals(name)) {
                return isDerived(transferObjectRelation);
            } else if ("isParametrizedRelation".equals(name)) {
                return isParametrizedRelation(transferObjectRelation);
            } else if ("isRelationOptionalType".equals(name)) {
                return isRelationOptionalType(transferObjectRelation);
            } else if ("isParameterTypeEmpty".equals(name)) {
                return isParameterTypeEmpty(transferObjectRelation);
            } else if ("hasParam".equals(name)) {
                return !isParameterTypeEmpty(transferObjectRelation);
            } else if ("relationParameterType".equals(name)) {
                return relationParameterType(transferObjectRelation);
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

    public static boolean isCreateAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerived(transferObjectRelation)) {
            return false;
        }
        if (isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
            return false;
        }
        Optional<Relation> opposite = opposite(transferObjectRelation);
        if (opposite.isPresent() && opposite.get().getCardinality().getLower() == 1) {
            return false;
        } else {
            return true;
        }
    }

    public static boolean isSetAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerived(transferObjectRelation)) {
            return false;
        }
        if (isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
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

    public static boolean isUnsetAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerived(transferObjectRelation)) {
            return false;
        }
        if (isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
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

    public static boolean isAddAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerived(transferObjectRelation)) {
            return false;
        }
        if (isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getUpper() == -1) {
            return true;
        }
        return false;
    }

    public static boolean isRemoveAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerived(transferObjectRelation)) {
            return false;
        }
        if (isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getUpper() == -1) {
            return true;
        }
        return false;
    }

    public static boolean isDerived(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null && !(transferObjectRelation.getBinding() instanceof ReferenceAccessor);
    }

    public static boolean isParametrizedRelation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null
                && (transferObjectRelation.getBinding() instanceof ReferenceAccessor)
                && ((ReferenceAccessor) transferObjectRelation.getBinding()).getGetterExpression().getParameterType() != null;
    }

    public static boolean isRelationOptionalType(TransferObjectRelation transferObjectRelation) {
        return StoredVariableHelper.isGenerateOptionalTypes() && !transferObjectRelation.isRequired();
    }

    public static boolean isParameterTypeEmpty(TransferObjectRelation transferObjectRelation) {
        if (isParametrizedRelation(transferObjectRelation)) {
            TransferObjectType parameterType = ((ReferenceAccessor) transferObjectRelation.getBinding())
                    .getGetterExpression().getParameterType();
            return parameterType.getAttributes().size() == 0;
        } else {
            return true;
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


}
