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

import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType;
import hu.blackbelt.judo.meta.psm.data.EntityType;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.*;

import java.util.*;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.AttributeHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ModelHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.RelationHelper.*;

@TemplateHelper
public class ObjectTypeHelper extends StaticMethodValueResolver {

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

    public static boolean isQueryCustomizer(TransferObjectType transferObjectType) {
        return transferObjectType.isQueryCustomizer();
    }

    public static boolean isMetadataType(TransferObjectType transferObjectType) {
        return metadataTypes(getSpecifiedContainer(transferObjectType, Model.class)).contains(transferObjectType);
    }

    public static boolean isGetRangeInputType(TransferObjectType transferObjectType) {
        return getRangeInputTypes(getSpecifiedContainer(transferObjectType, Model.class)).contains(transferObjectType);
    }

    /** Output types of GET_METADATA operations and the targets of their relations; computed once per run. */
    private static Set<TransferObjectType> metadataTypes(Model model) {
        return cached(model, Arrays.asList("sdk-core.metadataTypes", model), () -> {
            Set<TransferObjectType> types = Collections.newSetFromMap(new IdentityHashMap<>());
            modelWrapper(model).getStreamOfPsmServiceTransferOperation()
                    .filter(o -> o.getBehaviour() != null
                            && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.GET_METADATA
                            && o.getOutput() != null)
                    .forEach(o -> {
                        types.add(o.getOutput().getType());
                        o.getOutput().getType().getRelations().forEach(r -> types.add(r.getTarget()));
                    });
            return types;
        });
    }

    /** Input types of GET_RANGE operations; computed once per run. */
    private static Set<TransferObjectType> getRangeInputTypes(Model model) {
        return cached(model, Arrays.asList("sdk-core.getRangeInputTypes", model), () -> {
            Set<TransferObjectType> types = Collections.newSetFromMap(new IdentityHashMap<>());
            modelWrapper(model).getStreamOfPsmServiceTransferOperation()
                    .filter(o -> o.getBehaviour() != null
                            && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.GET_RANGE
                            && o.getInput() != null)
                    .forEach(o -> types.add(o.getInput().getType()));
            return types;
        });
    }

    public static boolean isDao(TransferObjectType transferObjectType) {
        return !(transferObjectType instanceof AbstractActorType)
                && !hasAnnotation(transferObjectType.getAnnotations(), "ParameterObject")
                && !transferObjectType.isQueryCustomizer()
                && !isMetadataType(transferObjectType)
                && !isGetRangeInputType(transferObjectType);
    }

    public static EntityType getEntity(TransferObjectType transferObjectType) {
        EntityType entityType = entitiesByDefaultRepresentation(getSpecifiedContainer(transferObjectType, Model.class))
                .get(transferObjectType);
        if (entityType == null) {
            throw new IllegalArgumentException("Entity representation not found: " + transferObjectType.getName());
        }
        return entityType;
    }

    public static boolean isEntity(TransferObjectType transferObjectType) {
        return entitiesByDefaultRepresentation(getSpecifiedContainer(transferObjectType, Model.class))
                .containsKey(transferObjectType);
    }

    /** Entity types by their default representation (first one wins, as findFirst did); computed once per run. */
    private static Map<TransferObjectType, EntityType> entitiesByDefaultRepresentation(Model model) {
        return cached(model, Arrays.asList("sdk-core.entitiesByDefaultRepresentation", model), () -> {
            Map<TransferObjectType, EntityType> entities = new IdentityHashMap<>();
            modelWrapper(model).getStreamOfPsmDataEntityType()
                    .filter(e -> e.getDefaultRepresentation() != null)
                    .forEach(e -> entities.putIfAbsent(e.getDefaultRepresentation(), e));
            return entities;
        });
    }

    public static boolean isInitializer(TransferObjectType transferObjectType) {
        return !(transferObjectType instanceof AbstractActorType)
                //&& !isActorType(transferObjectType)
                && (!hasAnnotation(transferObjectType.getAnnotations(), "ParameterObject")
                && !transferObjectType.isQueryCustomizer()
                && !isMetadataType(transferObjectType)
                && !isGetRangeInputType(transferObjectType));
    }

    public static boolean isFaultType(TransferObjectType transferObjectType) {
        return faultTypes(getSpecifiedContainer(transferObjectType, Model.class)).contains(transferObjectType);
    }

    /**
     * Fault types of all transfer operations; computed once per run (was a walk over every operation of the model per
     * call, which made {@code ModelHelper.allFaultTransferObjectType} O(types × model)).
     */
    private static Set<TransferObjectType> faultTypes(Model model) {
        return cached(model, Arrays.asList("sdk-core.faultTypes", model), () -> {
            Set<TransferObjectType> types = Collections.newSetFromMap(new IdentityHashMap<>());
            modelWrapper(model).getStreamOfPsmServiceTransferOperation()
                    .forEach(o -> o.getFaults().forEach(f -> types.add(f.getType())));
            return types;
        });
    }

    public static boolean isMapped(TransferObjectType transferObjectType) {
        return (transferObjectType instanceof MappedTransferObjectType);
    }

    public static boolean hasOperation(TransferObjectType transferObjectType) {
        return transferObjectType.getOperations().size() > 0;
    }

    public static boolean hasAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().size() > 0;
    }


    public static boolean hasCustomOperation(TransferObjectType transferObjectType) {
        return transferObjectType.getOperations().stream().filter(OperationHelper::isCustomOperation).count() > 0;
    }


    public static boolean hasNonQueryAndNonDefaultValueAttributes(TransferObjectType transferObjectType) {
        return !allNonQueryAndNonDefaultValueAttributes(transferObjectType).isEmpty();
    }

    public static boolean hasEmbeddedMappedRelation(TransferObjectType transferObjectType) {
        return !allEmbeddedMappedRelation(transferObjectType).isEmpty();
    }

    public static boolean hasEmbeddedTransientRelation(TransferObjectType transferObjectType) {
        return !allEmbeddedTransientRelation(transferObjectType).isEmpty();
    }

    public static boolean hasEmbeddedMappedOrTransientRelation(TransferObjectType transferObjectType) {
        return !allEmbeddedMappedOrTransientRelation(transferObjectType).isEmpty();
    }

    public static boolean hasRelation(TransferObjectType transferObjectType) {
        return !transferObjectType.getRelations().isEmpty();
    }


/*
    public static void collectOperations(TransferObjectType transferObjectType, Set<TransferOperation> operations) {

        operations.addAll(transferObjectType.getOperations());
        if (isMapped(transferObjectType)) {
            MappedTransferObjectType mappedTransferObjectType = (MappedTransferObjectType) transferObjectType;
            EntityType entityType = mappedTransferObjectType.getEntityType();
            for (EntityType superType : entityType.getSuperEntityTypes()) {
            }
        }
        if (transferObjectType.)
    }
*/

    public static List<TransferOperation> allOperations(TransferObjectType transferObjectType) {
        return transferObjectType.getOperations().stream()
                .filter(o -> o.getBehaviour() == null)
                .collect(Collectors.toList());
    }

    public static List<TransferAttribute> allParametrizedAttributes(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream()
                .filter(a -> isParametrizedAttribute(a))
                .collect(Collectors.toList());
    }

    public static List<TransferAttribute> allAttributes(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream().filter(a -> !isParametrizedAttribute(a)).collect(Collectors.toList());
    }

    public static List<TransferAttribute> allNonQueryAndNonDefaultValueAttributes(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream()
                .filter(a -> !isQueryOrDefaultValueAttribute(a))
                .toList();
    }

    public static List<TransferObjectRelation> allRelationsWithQueryCustomizer(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> r.isCollection())
                .collect(Collectors.toList());
    }

    public static List<TransferAttribute> allTransferAttributesForQuery(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream()
                .filter(a -> isDerivedAttribute(a) && !hasDefaultValueAnnotation(a))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allEmbeddedMappedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> r.isEmbedded()
                        && !isParameterizedRelation(r)
                        && isMapped(r.getTarget()))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allEmbeddedTransientRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> r.isEmbedded()
                        && !isParameterizedRelation(r)
                        && !isMapped(r.getTarget()))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allEmbeddedMappedOrTransientRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> r.isEmbedded()
                        && !isParameterizedRelation(r))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allParameterizedRelation(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> isParameterizedRelation(r))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allRelations(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> !isParameterizedRelation(r))
                .filter(r -> isMapped(r.getTarget()))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allSingleRelations(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> !r.isCollection())
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allMultiRelations(TransferObjectType transferObjectType) {
        return allRelations(transferObjectType).stream()
                .filter(r -> r.isCollection())
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allAssociations(TransferObjectType transferObjectType) {
        return transferObjectType.getRelations().stream()
                .filter(r -> !isParameterizedRelation(r))
                .filter(r -> isMapped(r.getTarget()))
                .filter(r -> !r.isEmbedded())
                .collect(Collectors.toList());
    }


    public static List<TransferObjectRelation> allSingleAssociations(TransferObjectType transferObjectType) {
        return allAssociations(transferObjectType).stream()
                .filter(r -> !r.isCollection())
                .collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allMultiAssociations(TransferObjectType transferObjectType) {
        return allAssociations(transferObjectType).stream()
                .filter(r -> r.isCollection())
                .collect(Collectors.toList());
    }

    public static boolean transferObjectHasAnyAssociation(TransferObjectType transferObjectType) {
        return allAssociations(transferObjectType).size() > 0;
    }

}
