package hu.blackbelt.judo.psm.generator.sdk.core;

import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.Relation;
import hu.blackbelt.judo.meta.psm.derived.ReferenceAccessor;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.PsmModelHelper.modelWrapper;
import static hu.blackbelt.judo.psm.generator.sdk.core.TransferObjectTypeHelper.isMapped;

public class RelationHelper {
    public static List<TransferObjectType> allRelationTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(TransferObjectTypeHelper::isDao)
                .filter(t -> t.getRelations().size() > 0)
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

    public static Boolean isSetAllowed(TransferObjectRelation transferObjectRelation) {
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

    public static Boolean isUnsetAllowed(TransferObjectRelation transferObjectRelation) {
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

    public static Boolean isAddAllowed(TransferObjectRelation transferObjectRelation) {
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

    public static Boolean isRemoveAllowed(TransferObjectRelation transferObjectRelation) {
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

    public static Boolean isDerived(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null && !(transferObjectRelation.getBinding() instanceof ReferenceAccessor);
    }

    public static Boolean isParametrizedRelation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null
                && (transferObjectRelation.getBinding() instanceof ReferenceAccessor)
                && ((ReferenceAccessor) transferObjectRelation.getBinding()).getGetterExpression().getParameterType() != null;
    }

}
