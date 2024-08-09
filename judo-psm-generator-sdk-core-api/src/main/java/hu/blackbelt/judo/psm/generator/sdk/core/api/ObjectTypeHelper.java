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

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType;
import hu.blackbelt.judo.meta.psm.data.EntityType;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.*;

import java.util.*;
import java.util.concurrent.ExecutionException;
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
                && !(transferObjectType instanceof AbstractActorType)
                && !transferObjectType.isQueryCustomizer()
                && !isMetadataType(transferObjectType)
                && !isGetRangeInputType(transferObjectType);
    }

    private static CacheLoader<TransferObjectType, EntityType> getEntityCacheLoader = new CacheLoader<>() {
        @Override
        public EntityType load(TransferObjectType key) {
            return getEntityForCache(key);
        }
    };

    private static LoadingCache<TransferObjectType, EntityType> getEntityLoadingCache =
            CacheBuilder.newBuilder()
                    .build(getEntityCacheLoader);

    public static EntityType getEntity(TransferObjectType transferObjectType) {
        try {
            return getEntityLoadingCache.get(transferObjectType);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    private static EntityType getEntityForCache(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model).getStreamOfPsmDataEntityType()
                .filter(e -> e.getDefaultRepresentation() == transferObjectType).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Entity representation not found: " + transferObjectType.getName()));
    }


    private static CacheLoader<TransferObjectType, Boolean> isEntityCacheLoader = new CacheLoader<>() {
        @Override
        public Boolean load(TransferObjectType key) {
            return isEntityForCache(key);
        }
    };

    private static LoadingCache<TransferObjectType, Boolean> isEntityLoadingCache =
            CacheBuilder.newBuilder()
                    .build(isEntityCacheLoader);

    public static boolean isEntity(TransferObjectType transferObjectType) {
        try {
            return isEntityLoadingCache.get(transferObjectType);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean isEntityForCache(TransferObjectType transferObjectType) {
        Model model = getSpecifiedContainer(transferObjectType, Model.class);
        return modelWrapper(model).getStreamOfPsmDataEntityType()
                .filter(e -> e.getDefaultRepresentation() == transferObjectType).findFirst().isPresent();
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
