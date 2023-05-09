package hu.blackbelt.judo.psm.generator.sdk.core.internal.wrapper;

/*-
 * #%L
 * JUDO PSM Generator SDK Core Spring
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

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.ThreadLocalContextHolder;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.namespace.Namespace;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferOperation;
import hu.blackbelt.judo.meta.psm.service.UnboundOperation;
import hu.blackbelt.judo.psm.generator.sdk.core.api.OperationHelper;

import java.util.List;
import java.util.stream.Collectors;

import static com.github.jknack.handlebars.internal.lang3.StringUtils.capitalize;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ModelHelper.modelWrapper;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ObjectTypeHelper.*;

@TemplateHelper
public class InternalWrapperHelper extends StaticMethodValueResolver {

    public static synchronized String getInternalWrapperPrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("internalWrapperPrefix");
    }

    public static String internalWrapperPackageName() {
        return (getInternalWrapperPrefixLocal().equals("") ? "" : getInternalWrapperPrefixLocal() + ".");
    }

    public static String internalWrapperParentPath(TransferObjectType transferObjectType) {
        return internalWrapperPackageName().replaceAll("\\.", "/" ) +
                namedElementParentPath(transferObjectType);
    }

    public static String operationsDispatcherWrapperPackageName(TransferObjectType transferObjectType) {
        return internalWrapperPackageName() + namedElementPackageName(transferObjectType);
    }

    public static String operationsDispatcherWrapperFqName(TransferObjectType transferObjectType) {
        return operationsDispatcherWrapperPackageName(transferObjectType) + "." + operationsDispatcherWrapperName(transferObjectType);
    }

    public static String operationsDispatcherWrapperName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(namedElementOriginalName(transferObjectType)) + "OperationsDispatcherWrapper");
    }

    public static String operationsExchangeFunctionsName(TransferOperation transferObjectType) {
        return StringUtils.capitalize(safeName(namedElementOriginalName(transferObjectType)) + "ExchangeFunctions");
    }


    public static String operationsExchangeFunctionsParentPath(TransferOperation transferOperation) {
        return internalWrapperPackageName().replaceAll("\\.", "/" ) +
                namedElementParentPath((NamedElement) transferOperation.eContainer());
    }

    public static String operationsExchangeFunctionsPackageName(TransferOperation transferOperation) {
        return internalWrapperPackageName() + namedElementPackageName((NamedElement) transferOperation.eContainer());
    }

    public static String operationsExchangeFunctionsFqName(TransferOperation transferOperation) {
        return operationsExchangeFunctionsPackageName(transferOperation) + "." + operationsExchangeFunctionsName(transferOperation);
    }

    public static List<TransferOperation> allExchangeOperations(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferOperation()
                .filter(o -> (isMapped((TransferObjectType) o.eContainer()) && isEntity((MappedTransferObjectType) o.eContainer())
                        || (o instanceof UnboundOperation)))
                .filter(o -> o.getBehaviour() == null)
                .collect(Collectors.toList());
    }

}
