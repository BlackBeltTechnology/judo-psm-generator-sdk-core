package hu.blackbelt.judo.psm.generator.sdk.core.operation;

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
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferOperation;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.safeName;

@TemplateHelper
public class OperationHelper extends StaticMethodValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof TransferOperation) {
            TransferOperation transferOperation = (TransferOperation) context;
            if ("container".equals(name)) {
                return transferOperation.eContainer();
            } else if ("hasParam".equals(name)) {
                return hu.blackbelt.judo.psm.generator.sdk.core.api.OperationHelper.hasParam(transferOperation);
            }
        }
        return super.resolve(context, name);
    }

    public static synchronized String getOperationPrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("operationPrefix");
    }

    public static String operationPackageName() {
        return (getOperationPrefixLocal().equals("") ? "" : getOperationPrefixLocal() + ".");
    }

    public static String transferOperationParentPath(TransferOperation transferOperation) {
        return operationPackageName().replaceAll("\\.", "/" ) +
                namedElementParentPath((NamedElement) transferOperation.eContainer());
    }

    public static String transferOperationPackageName(TransferOperation transferOperation) {
        return operationPackageName() + namedElementPackageName((NamedElement) transferOperation.eContainer());
    }

    public static String transferOperationFqName(TransferOperation transferOperation) {
        return transferOperationPackageName(transferOperation) + "." + customOperationName(transferOperation);
    }

    public static String customOperationName(TransferOperation transferOperation) {
        return StringUtils.capitalize(safeName(transferOperation.getName()));
    }
}
