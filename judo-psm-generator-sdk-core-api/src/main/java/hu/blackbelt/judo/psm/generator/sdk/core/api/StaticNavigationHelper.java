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
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import java.util.HashSet;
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

    public static TransferObjectType staticNavigationTargetTransferObjectType(StaticNavigation staticNavigation) {
        Model model = getSpecifiedContainer(staticNavigation, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceMappedTransferObjectType()
                .filter(o -> o.getEntityType() == staticNavigation.getTarget())
                .findAny().orElseThrow(() -> new IllegalArgumentException("Could not find TransferObjectType for " + staticNavigation.getName()));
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
