package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.ValueResolver;
import hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.psm.service.*;
import hu.blackbelt.judo.meta.psm.type.EnumerationType;
import hu.blackbelt.judo.meta.psm.type.Primitive;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.AttributeHelper.isParametrizedAttribute;
import static hu.blackbelt.judo.psm.generator.sdk.core.ModelHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.RelationHelper.*;

public class ObjectTypeHelper implements ValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof TransferObjectType) {
            TransferObjectType transferObjectType = (TransferObjectType) context;
            if ("container".equals(name)) {
                return transferObjectType.eContainer();
            } else if ("isActorType".equals(name)) {
                return isActorType(transferObjectType);
            } else if ("isOptional".equals(name)) {
                return isOptional(transferObjectType);
            } else if ("isQueryCustomizer".equals(name)) {
                return isQueryCustomizer(transferObjectType);
            } else if ("isMetadataType".equals(name)) {
                return isMetadataType(transferObjectType);
            } else if ("isGetRangeInputType".equals(name)) {
                return isGetRangeInputType(transferObjectType);
            } else if ("isDao".equals(name)) {
                return isDao(transferObjectType);
            } else if ("isInitializer".equals(name)) {
                return isInitializer(transferObjectType);
            } else if ("isFaultType".equals(name)) {
                return isFaultType(transferObjectType);
            } else if ("isMapped".equals(name)) {
                return isMapped(transferObjectType);
            } else if ("hasOperation".equals(name)) {
                return hasOperation(transferObjectType);
            } else if ("hasAttribute".equals(name)) {
                return hasAttribute(transferObjectType);
            } else if ("allOperations".equals(name)) {
                return allOperations(transferObjectType);
            } else if ("allParametrizedAttribute".equals(name)) {
                return allParametrizedAttribute(transferObjectType);
            } else if ("allAttribute".equals(name)) {
                return allAttribute(transferObjectType);
            } else if ("transferRelationsForQuery".equals(name)) {
                return transferRelationsForQuery(transferObjectType);
            } else if ("allEmbeddedRelation".equals(name)) {
                return allEmbeddedRelation(transferObjectType);
            } else if ("allEmbeddedMappedRelation".equals(name)) {
                return allEmbeddedMappedRelation(transferObjectType);
            } else if ("allParametrizedRelation".equals(name)) {
                return allParametrizedRelation(transferObjectType);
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

    public static boolean isActorType(TransferObjectType transferObjectType) {
        return transferObjectType.getActorType() != null;
    }

    public static boolean isOptional(TransferObjectType transferObjectType) {
        return transferObjectType.isOptional();
    }

    public static boolean isQueryCustomizer(TransferObjectType transferObjectType) {
        return transferObjectType.isQueryCustomizer();
    }

    public static boolean isMetadataType(TransferObjectType transferObjectType) {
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

    public static boolean isGetRangeInputType(TransferObjectType transferObjectType) {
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

    public static boolean isDao(TransferObjectType transferObjectType) {
        return !isOptional(transferObjectType)
                //&& !isActorType(transferObjectType)
                && !(transferObjectType instanceof AbstractActorType)
                && (!(transferObjectType instanceof UnmappedTransferObjectType) || transferRelationsForQuery(transferObjectType).size() > 0)
                && !transferObjectType.isQueryCustomizer()
                && !isMetadataType(transferObjectType)
                && !isGetRangeInputType(transferObjectType);
    }

    public static boolean isInitializer(TransferObjectType transferObjectType) {
        return !isOptional(transferObjectType)
                //&& !isActorType(transferObjectType)
                && !(transferObjectType instanceof AbstractActorType)
                && (!(transferObjectType instanceof UnmappedTransferObjectType)
                && !transferObjectType.isQueryCustomizer()
                && !isMetadataType(transferObjectType)
                && !isGetRangeInputType(transferObjectType));
    }

    public static boolean isFaultType(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceTransferOperation()
                .anyMatch(o ->
                        o.getFaults().stream().map(f -> f.getType()).filter(t -> t == transferObjectType).findAny().isPresent()
                );
    }

    public static boolean isMapped(TransferObjectType transferObjectType) {
        return  (transferObjectType instanceof MappedTransferObjectType);
    }

    public static boolean hasOperation(TransferObjectType transferObjectType) {
        return transferObjectType.getOperations().size() > 0;
    }

    public static boolean hasAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().size() > 0;
    }

    public static List<TransferOperation> allOperations(TransferObjectType transferObjectType) {
        return transferObjectType.getOperations().stream()
                .filter(o -> o.getBehaviour() == null)
                .collect(Collectors.toList());
    }

    public static List<TransferAttribute> allParametrizedAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream()
                .filter(a -> isParametrizedAttribute(a))
                .collect(Collectors.toList());
    }

    public static List<TransferAttribute> allAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream().filter(a -> !isParametrizedAttribute(a)).collect(Collectors.toList());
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
}
