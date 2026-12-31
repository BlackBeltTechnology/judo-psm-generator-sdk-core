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
import hu.blackbelt.judo.meta.psm.data.*;
import hu.blackbelt.judo.meta.psm.derived.*;
import hu.blackbelt.judo.meta.psm.service.*;

import java.util.Optional;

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
                return isParameterizedRelation(transferObjectRelation);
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
        if (!isMapped(transferObjectRelation.getTarget())) {
            return false;
        }
        if (transferObjectRelation.getTarget() instanceof MappedTransferObjectType && ((MappedTransferObjectType) transferObjectRelation.getTarget()).isAbstract()) {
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
        if (!isMapped(transferObjectRelation.getTarget())) {
            return false;
        }
        if (isContainment(transferObjectRelation)) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getLower() == 0) {
            Optional<Relation> opposite = opposite(transferObjectRelation);
            return opposite.isEmpty() || opposite.get().getCardinality().getLower() != 1;
        } else {
            return transferObjectRelation.getCardinality().getLower() == 1;
        }
    }

    public static boolean isUnsetAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerivedRelation(transferObjectRelation)) {
            return false;
        }
        if (!isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
            return false;
        }
        if (!isMapped(transferObjectRelation.getTarget())) {
            return false;
        }
        if (isContainment(transferObjectRelation)) {
            return false;
        }
        if (transferObjectRelation.getCardinality().getLower() == 0) {
            Optional<Relation> opposite = opposite(transferObjectRelation);
            return opposite.isEmpty() || opposite.get().getCardinality().getLower() != 1;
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
        if (!isMapped(transferObjectRelation.getTarget())) {
            return false;
        }
        if (isContainment(transferObjectRelation)) {
            return false;
        }
        return transferObjectRelation.getCardinality().getUpper() == -1 || transferObjectRelation.getCardinality().getUpper() > 1;
    }

    public static boolean isRemoveAllowed(TransferObjectRelation transferObjectRelation) {
        if (isDerivedRelation(transferObjectRelation)) {
            return false;
        }
        if (!isMapped((TransferObjectType) transferObjectRelation.eContainer())) {
            return false;
        }
        if (!isMapped(transferObjectRelation.getTarget())) {
            return false;
        }
        if (isContainment(transferObjectRelation)) {
            return false;
        }
        // the runtime refuses to go below the lower bound, so nothing can be removed from a fixed size (n..n)
        final int upper = transferObjectRelation.getCardinality().getUpper();
        return upper == -1 || upper > 1 && transferObjectRelation.getCardinality().getLower() < upper;
    }

    public static boolean isTransient(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.isEmbedded() && !isMapped(transferObjectRelation.getTarget());
    }

    public static boolean isContainment(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() instanceof Containment;
    }

    public static boolean isDerivedRelation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null && transferObjectRelation.getBinding() instanceof ReferenceAccessor;
    }

    public static boolean isStaticNavigation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null && transferObjectRelation.getBinding() instanceof StaticNavigation;
    }

    public static boolean isParameterizedRelation(TransferObjectRelation transferObjectRelation) {
        return transferObjectRelation.getBinding() != null
                && (transferObjectRelation.getBinding() instanceof ReferenceAccessor)
                && ((ReferenceAccessor) transferObjectRelation.getBinding()).getGetterExpression().getParameterType() != null;
    }

    public static boolean isRelationOptionalType(TransferObjectRelation transferObjectRelation) {
        return StoredVariableHelper.isGenerateOptionalTypes() && !transferObjectRelation.isRequired();
    }

    public static boolean isRelationOptionalTypeAndNotCollection(TransferObjectRelation transferObjectRelation) {
        return isRelationOptionalType(transferObjectRelation) && !transferObjectRelation.isCollection();
    }


    public static boolean isParameterTypeEmpty(TransferObjectRelation transferObjectRelation) {
        if (isParameterizedRelation(transferObjectRelation)) {
            TransferObjectType parameterType = ((ReferenceAccessor) transferObjectRelation.getBinding())
                    .getGetterExpression().getParameterType();
            return parameterType.getAttributes().size() == 0;
        } else {
            return true;
        }
    }

    public static TransferObjectType relationParameterType(TransferObjectRelation transferObjectRelation) {
        if (isParameterizedRelation(transferObjectRelation)) {
            TransferObjectType parameterType = ((ReferenceAccessor) transferObjectRelation.getBinding())
                    .getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) transferObjectRelation.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + transferObjectRelation.getName());
        }
    }



    public static boolean relationHasRange(TransferObjectRelation transferObjectRelation) {
        return (transferObjectRelation.getRange() instanceof ReferenceAccessor)
                && transferObjectRelation.getRange().getGetterExpression().getExpression() != null
                && !transferObjectRelation.getRange().getGetterExpression().getExpression().isBlank();
    }


}
