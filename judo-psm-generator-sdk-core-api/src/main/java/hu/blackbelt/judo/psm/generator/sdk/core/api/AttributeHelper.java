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
import hu.blackbelt.judo.meta.psm.data.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.psm.derived.DataProperty;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.namespace.Annotation;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.*;
import lombok.Data;
import org.eclipse.emf.common.util.EList;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.className;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.namedElementApiPackageName;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.fqName;

@TemplateHelper
public class AttributeHelper extends StaticMethodValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof TransferAttribute) {
            TransferAttribute transferAttribute = (TransferAttribute) context;
            if ("container".equals(name)) {
                return transferAttribute.eContainer();
            } else if ("hasParam".equals(name)) {
                return isParametrizedAttribute(transferAttribute);
            }
        }
        return super.resolve(context, name);
    }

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

    public static boolean isQueryAttribute(TransferAttribute transferAttribute) {
        return isParametrizedAttribute(transferAttribute) || hasQueryWithoutParamAnnotation(transferAttribute);
    }

    public static boolean isPrimitiveFieldOrADerived(TransferAttribute transferAttribute) {
        return isPrimitiveAttribute(transferAttribute) || hasDerivedAnnotation(transferAttribute);
    }

    public static boolean isPrimitiveAttribute(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (!(transferAttribute.getBinding() instanceof PrimitiveAccessor));
    }

    public static boolean hasDerivedAnnotation(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && ((PrimitiveAccessor) transferAttribute.getBinding()).getAnnotations()
                .stream().filter(a -> a.getName().equals("Derived")).findAny().isPresent();
    }

    public static boolean hasQueryWithoutParamAnnotation(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && ((PrimitiveAccessor) transferAttribute.getBinding()).getAnnotations()
                .stream().filter(a -> a.getName().equals("QueryWithoutParameter")).findAny().isPresent();
    }

    public static boolean isDerivedAttribute(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor);
    }

    public static boolean isStaticData(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof StaticData);
    }

    public static boolean isOptionalAttribute(TransferAttribute transferAttribute) {
        return StoredVariableHelper.isGenerateOptionalTypes() && !transferAttribute.isRequired();
    }

    public static String attributeParameterTypeFqName(TransferAttribute transferAttribute) {
        return namedElementApiPackageName(attributeParameterType(transferAttribute)) + "." +
                className(attributeParameterType(transferAttribute));
    }

    public static TransferObjectType attributeParameterType(TransferAttribute transferAttribute) {
        if (isParametrizedAttribute(transferAttribute)) {
            TransferObjectType parameterType = ((PrimitiveAccessor) transferAttribute.getBinding())
                    .getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) transferAttribute.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + transferAttribute.getName());
        }
    }

    public static boolean hasAnnotation(EList<Annotation> annotations, String name){
        return annotations.stream().anyMatch(ann -> name.equals(ann.getName()));
    }


}
