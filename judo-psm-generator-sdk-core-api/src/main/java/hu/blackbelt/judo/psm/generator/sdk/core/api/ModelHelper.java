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

import hu.blackbelt.judo.generator.commons.ModelCache;
import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.*;
import hu.blackbelt.judo.meta.psm.support.PsmModelResourceSupport;
import hu.blackbelt.judo.meta.psm.type.*;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.ObjectTypeHelper.allAssociations;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ObjectTypeHelper.isDao;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.RelationHelper.isDerivedRelation;

@TemplateHelper
public class ModelHelper extends StaticMethodValueResolver {

    /**
     * Returns the resource support of the model's ResourceSet. Building it mutates the ResourceSet (URI handlers,
     * resource creation), so it is built once per generation run (see {@link ModelCache}) and always under the
     * class lock.
     */
    public static PsmModelResourceSupport modelWrapper(Model model) {
        Resource resource = model.eResource();
        return cached(model, Arrays.asList("sdk-core.modelWrapper", resource.getURI()), () -> {
            synchronized (ModelHelper.class) {
                return PsmModelResourceSupport.psmModelResourceSupportBuilder()
                        .resourceSet(resource.getResourceSet()).uri(resource.getURI())
                        .build();
            }
        });
    }

    /**
     * Memoizes {@code loader} for the current generation run of the anchor's ResourceSet (see {@link ModelCache});
     * outside a run the loader is called directly. Package-private: not a template helper.
     */
    static <T> T cached(EObject anchor, Object key, Supplier<T> loader) {
        Resource resource = anchor == null ? null : anchor.eResource();
        return ModelCache.get(resource == null ? null : resource.getResourceSet(), key, loader);
    }

    @SuppressWarnings("unchecked")
    public static <T extends EObject> T getSpecifiedContainer(EObject object, Class<T> clazz) {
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


    public static List<StaticNavigation> allStaticNavigation(Model model) {
        return modelWrapper(model).getStreamOfPsmDerivedStaticNavigation()
                .collect(Collectors.toList());
    }

    public static List<StaticData> allStaticData(Model model) {
        return modelWrapper(model).getStreamOfPsmDerivedStaticData()
                .collect(Collectors.toList());
    }

    public static List<EnumerationType> allEnumType(Model model) {
        return modelWrapper(model).getStreamOfPsmTypeEnumerationType()
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allAttributesTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isDao)
                .filter(t -> t.getAttributes().size() > 0)
                .collect(Collectors.toList());
    }

    public static String documentation(NamedElement namedElement) {
        return namedElement.getDocumentation();
    }

    public static boolean hasDocumentation(NamedElement namedElement) {
        if (namedElement == null) {
            return false;
        }
        return namedElement.getDocumentation() != null &&
                namedElement.getDocumentation().trim().length() > 0;
    }

    public static String jclImplementation(TransferOperation transferOperation) {
        return transferOperation.getImplementation().getBody();
    }

    public static boolean hasJclImplementation(TransferOperation operation) {
        return operation != null
                && operation.getImplementation() != null
                && operation.getImplementation().getBody() != null
                && !operation.getImplementation().getBody().isBlank();
    }

    public static List<TransferObjectType> allInitializerTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isInitializer)
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allFaultTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isFaultType)
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allMappedTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceMappedTransferObjectType().collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allTransferRelationTypeForQuery(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectRelation()
                .filter(r -> isDao((TransferObjectType) r.eContainer()))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allRelationTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isDao)
                .filter(t -> t.getRelations().size() > 0)
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allTransferObjectTypesHasAnyAssociations(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(t -> allAssociations(t).size() > 0)
                .collect(Collectors.toList());
    }

    public static List<TransferOperation> allCustomizableOperations(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferOperation()
                .filter(o -> o.getBehaviour() == null)
                .collect(Collectors.toList());
    }

    public static List<TransferOperation> allCustomOperations(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferOperation()
                .filter(o -> o.getBehaviour() == null)
                .filter(OperationHelper::isCustomOperation)
                .collect(Collectors.toList());
    }

}
