package hu.blackbelt.judo.psm.generator.sdk.core.emty.custom.operation.osgi;

/*-
 * #%L
 * JUDO PSM Generator SDK Core Implementation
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
import hu.blackbelt.judo.meta.psm.service.TransferOperation;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.*;

@TemplateHelper
public class JavaEmptyCustomOperationOsgiHelper extends StaticMethodValueResolver {

    public static synchronized String getEmptyCustomOperationOsgiPrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("emptyCustomOperationOsgiPrefix");
    }

    //public static String decorateWithAsterisks2(String text) {
    //    if (text == null) {
    //        return "";
    //    }
    //    System.out.println(text);
    //    String a = text.replace("\n", "\n * ");
    //    System.out.println(a);
    //    return a;
    //}

    public static String emptyCustomOperationOsgiBasePackageName() {
        return (getEmptyCustomOperationOsgiPrefixLocal().equals("") ? "" : getEmptyCustomOperationOsgiPrefixLocal() + ".");
    }


    public static String namedElementEmptyCustomOperationOsgiParentPath(NamedElement namedElement) {
        return emptyCustomOperationOsgiBasePackageName().replaceAll("\\.", "/" ) + namedElementParentPath(namedElement);
    }

    public static String namedElementEmptyCustomOperationOsgiPackageName(NamedElement namedElement) {
        return emptyCustomOperationOsgiBasePackageName() + namedElementPackageName(namedElement);
    }

    public static String namedElementEmptyCustomOperationOsgiFqName(NamedElement namedElement) {
        return namedElementEmptyCustomOperationOsgiPackageName(namedElement) + "." + safeName(namedElement.getName());
    }

    public static String emptyCustomOperationOsgiParentPath(TransferOperation transferOperation) {
        return emptyCustomOperationOsgiBasePackageName().replaceAll("\\.", "/" ) +
                namedElementParentPath((NamedElement) transferOperation.eContainer());
    }

    public static String emptyCustomOperationOsgiPackageName(TransferOperation transferOperation) {
        return emptyCustomOperationOsgiBasePackageName() + namedElementPackageName((NamedElement) transferOperation.eContainer());
    }
    public static String emptyCustomOperationOsgiName(TransferOperation transferObjectType) {
        return safeName(safeNamedElementOriginalNameForClassNames(transferObjectType)) + "CustomImplementation";
    }

    public static String emptyCustomOperationOsgiFqName(TransferOperation transferOperation) {
        return emptyCustomOperationOsgiPackageName(transferOperation) + "." + emptyCustomOperationOsgiName(transferOperation);
    }

}
