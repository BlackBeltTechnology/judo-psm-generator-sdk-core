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
import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.Relation;
import hu.blackbelt.judo.meta.psm.derived.ReferenceAccessor;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import java.util.*;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.fqName;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ObjectTypeHelper.isMapped;

@TemplateHelper
public class RelationHelper extends StaticMethodValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof TransferObjectRelation) {
            TransferObjectRelation transferObjectRelation = (TransferObjectRelation) context;
            if ("container".equals(name)) {
                return transferObjectRelation.eContainer();
            } else if ("hasParam".equals(name)) {
                return isParametrizedRelation(transferObjectRelation);
            }
        }
        return super.resolve(context, name);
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

    public static boolean isCreateAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerivedRelation(transferObjectRelation)) {
            return false;
        }
        if (!isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
            return false;
        }
        Optional<Relation> opposite = opposite(transferObjectRelation);
        if (opposite.isPresent() && opposite.get().getCardinality().getLower() == 1) {
            return false;
        } else {
            return true;
        }
    }

    public static boolean isSetAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerivedRelation(transferObjectRelation)) {
            return false;
        }
        if (!isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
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

    public static boolean isUnsetAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerivedRelation(transferObjectRelation)) {
            return false;
        }
        if (!isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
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

    public static boolean isAddAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerivedRelation(transferObjectRelation)) {
            return false;
        }
        if (!isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getUpper() == -1 || transferObjectRelation.getCardinality().getUpper() > 1) {
            return true;
        }
        return false;
    }

    public static boolean isRemoveAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerivedRelation(transferObjectRelation)) {
            return false;
        }
        if (!isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getUpper() == -1) {
            return true;
        }
        return false;
    }

    public static boolean isDerivedRelation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null && transferObjectRelation.getBinding() instanceof ReferenceAccessor;
    }

    public static boolean isStaticNavigation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null && transferObjectRelation.getBinding() instanceof StaticNavigation;
    }

    public static boolean isParametrizedRelation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null
                && (transferObjectRelation.getBinding() instanceof ReferenceAccessor)
                && ((ReferenceAccessor) transferObjectRelation.getBinding()).getGetterExpression().getParameterType() != null;
    }

    public static boolean isRelationOptionalType(TransferObjectRelation transferObjectRelation) {
        return StoredVariableHelper.isGenerateOptionalTypes(null) && !transferObjectRelation.isRequired();
    }

    public static boolean isParameterTypeEmpty(TransferObjectRelation transferObjectRelation) {
        if (isParametrizedRelation(transferObjectRelation)) {
            TransferObjectType parameterType = ((ReferenceAccessor) transferObjectRelation.getBinding())
                    .getGetterExpression().getParameterType();
            return parameterType.getAttributes().size() == 0;
        } else {
            return true;
        }
    }

    public static TransferObjectType relationParameterType(TransferObjectRelation transferObjectRelation) {
        if (isParametrizedRelation(transferObjectRelation)) {
            TransferObjectType parameterType = ((ReferenceAccessor) transferObjectRelation.getBinding())
                    .getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) transferObjectRelation.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + transferObjectRelation.getName());
        }
    }


}
