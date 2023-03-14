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
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.type.*;

@TemplateHelper
public class AttributeHelper extends StaticMethodValueResolver {

    public static boolean hasFilterType(TransferAttribute transferAttribute) {
        if (transferAttribute.getDataType() instanceof NumericType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof StringType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof BooleanType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof DateType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof TimestampType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof TimeType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof EnumerationType) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isParametrizedAttribute(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && ((PrimitiveAccessor) transferAttribute.getBinding()).getGetterExpression().getParameterType() != null;
    }

    public static boolean isOptionalAttribute(TransferAttribute transferAttribute) {
        return StoredVariableHelper.isGenerateOptionalTypes(null) && !transferAttribute.isRequired();
    }

}
