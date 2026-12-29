package hu.blackbelt.judo.psm.generator.sdk.core.guice.operation;

/*-
 * #%L
 * JUDO PSM Generator SDK Core Guice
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
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferOperation;
import org.apache.commons.lang3.StringUtils;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.internal.wrapper.InternalWrapperHelper.operationsExchangeFunctionsFqName;

@TemplateHelper
public class GuiceOperationHelper extends StaticMethodValueResolver {

    public static String guiceOperationProviderModuleName(Model model) {
        return StringUtils.capitalize(model.getName()) + "OperationModules";
    }

    public static String guiceProviderInitializerMethodName(TransferObjectType transferObjectType) {
        return methodName(initializerClassFqName(transferObjectType));
    }

    public static String guiceProviderOperationsMethodName(TransferObjectType transferObjectType) {
        return methodName(operationClassFqName(transferObjectType));
    }

    public static String guiceProviderExchangeFunctionsMethodName(TransferOperation transferOperation) {
        return methodName(operationsExchangeFunctionsFqName(transferOperation));
    }

    private static String methodName(String className) {
        return "provide__" + className.replace(".", "__");
    }
}
