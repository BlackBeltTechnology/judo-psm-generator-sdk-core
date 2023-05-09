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
import hu.blackbelt.judo.meta.psm.derived.ReferenceAccessor;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.DataType;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.fqName;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ModelHelper.getSpecifiedContainer;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ModelHelper.modelWrapper;

@TemplateHelper
public class StaticDataHelper extends StaticMethodValueResolver {
    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof StaticData) {
            StaticData staticData = (StaticData) context;
            if ("hasParam".equals(name)) {
                return isParametrizedStaticData(staticData);
            }
        } else if (context instanceof ReferenceAccessor) {
            ReferenceAccessor referenceAccessor = (ReferenceAccessor) context;
            if ("hasParam".equals(name)) {
                return isParametrizedReferenceAccessor(referenceAccessor);
            }
        }
        return super.resolve(context, name);
    }

    public static TransferObjectType staticDataParameterType(StaticData staticData) {
        if (isParametrizedStaticData(staticData)) {
            TransferObjectType parameterType = staticData.getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) staticData.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + staticData.getName());
        }
    }

    public static boolean isParametrizedStaticData(StaticData staticData) {
        return staticData.getGetterExpression().getParameterType() != null;
    }

    public static boolean isParametrizedReferenceAccessor(ReferenceAccessor referenceAccessor) {
        return referenceAccessor.getGetterExpression().getParameterType() != null;
    }

    public static DataType staticDataType(StaticData staticData) {
        return staticData.getDataType();
    }


}
