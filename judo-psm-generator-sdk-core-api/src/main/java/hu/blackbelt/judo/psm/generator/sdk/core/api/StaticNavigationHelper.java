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
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.namespace.Package;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.stream.Collectors;
import org.eclipse.emf.ecore.EObject;
import java.util.Map;
import java.util.Set;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.fqName;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ModelHelper.*;

@TemplateHelper
public class StaticNavigationHelper extends StaticMethodValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof StaticNavigation) {
            StaticNavigation staticNavigation = (StaticNavigation) context;
            if ("hasParam".equals(name)) {
                return isParametrizedStaticNavigation(staticNavigation);
            }
        }
        return super.resolve(context, name);
    }

    @Override
    public Object resolve(final Object context) {
        return UNRESOLVED;
    }

    @Override
    public Set<Map.Entry<String, Object>> propertySet(Object context) {
        return new HashSet<>();
    }

    /** Package holding the ESM default transfer object of each entity (esm2psm {@code CreateDefaultMappedTransferObjectTypeForEntity}). */
    static final String DEFAULT_TRANSFER_OBJECT_TYPES_PACKAGE = "_default_transferobjecttypes";

    /**
     * The transfer object whose query customizer a static navigation returns. Independent of element order
     * (ETL and Zeta esm2psm order the PSM differently): actor types are skipped, as no Attribute / Mask /
     * QueryCustomizer classes are generated for them; the entity's ESM default transfer object wins; otherwise the
     * first candidate in model order. See change: split-etl-artifacts.
     */
    public static TransferObjectType staticNavigationTargetTransferObjectType(StaticNavigation staticNavigation) {
        Model model = getSpecifiedContainer(staticNavigation, Model.class);
        List<MappedTransferObjectType> candidates = mappedTransferObjectTypesByEntity(model)
                .getOrDefault(staticNavigation.getTarget(), List.of());
        return candidates.stream()
                .filter(o -> isEntityDefaultTransferObjectType(o))
                .findFirst()
                .or(() -> candidates.stream().findFirst())
                .orElseThrow(() -> new IllegalArgumentException("Could not find TransferObjectType for " + staticNavigation.getName()));
    }

    /**
     * Non-actor mapped transfer object types per entity type, in model order; computed once per run (was a scan of
     * every mapped transfer object type per static navigation).
     */
    private static Map<Object, List<MappedTransferObjectType>> mappedTransferObjectTypesByEntity(Model model) {
        return cached(model, Arrays.asList("sdk-core.mappedTransferObjectTypesByEntity", model), () -> {
            Map<Object, List<MappedTransferObjectType>> result = new IdentityHashMap<>();
            modelWrapper(model)
                    .getStreamOfPsmServiceMappedTransferObjectType()
                    .filter(o -> !(o instanceof MappedActorType))
                    .forEach(o -> result.computeIfAbsent(o.getEntityType(), e -> new ArrayList<>()).add(o));
            return result;
        });
    }

    static boolean isEntityDefaultTransferObjectType(MappedTransferObjectType transferObjectType) {
        if (!transferObjectType.getName().equals(transferObjectType.getEntityType().getName())) {
            return false;
        }
        for (EObject c = transferObjectType.eContainer(); c instanceof Package; c = c.eContainer()) {
            if (DEFAULT_TRANSFER_OBJECT_TYPES_PACKAGE.equals(((Package) c).getName())) {
                return true;
            }
        }
        return false;
    }

    public static TransferObjectType staticNavigationParameterType(StaticNavigation staticNavigation) {
        if (isParametrizedStaticNavigation(staticNavigation)) {
            TransferObjectType parameterType = staticNavigation.getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(staticNavigation.getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + staticNavigation.getName());
        }
    }


    public static boolean isParametrizedStaticNavigation(StaticNavigation staticNavigation) {
        return staticNavigation.getGetterExpression().getParameterType() != null;
    }


}
