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
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.namedElementApiFqName;

@TemplateHelper
public class OperationHelper extends StaticMethodValueResolver {

    public static synchronized String getCustomOperationPrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("customOperationPrefix");
    }

    public static String customOperationPath() {
        return customOperationPackageName().replaceAll("\\.", "/" );
    }

    public static String customOperationPackageName() {
        return (getCustomOperationPrefixLocal().equals("") ? "" : getCustomOperationPrefixLocal());
    }

    /*
        public static EList<EOperation> getAllOperationDeclarations(final EClass clazz, boolean ignoreOverrides) {
        final EList<EOperation> allOperationDeclarations = new UniqueEList<>();
        allOperationDeclarations.addAll(getAllOperationNames(clazz).stream()
                .flatMap(operationName -> getOperationDeclarationsByName(clazz, operationName).stream())
                .collect(Collectors.toSet()));
        if (ignoreOverrides) {
            return ECollections.asEList(allOperationDeclarations.stream().filter(o -> !allOperationDeclarations.stream().anyMatch(sup -> !equals(o, sup) && o.isOverrideOf(sup))).collect(Collectors.toList()));
        } else {
            return allOperationDeclarations;
        }
    }




    @cached
operation ASM!EClass getSdkOperations() {
    return asmUtils.getAllOperationDeclarations(self, true)
        .select(op | not asmUtils.getBehaviour(op).isPresent());
}

@cached
operation ASM!EClass getCustomizableOperations() {
        return self.getSdkOperations()
            .select(op | ((asmUtils.isEntityType(self) and asmUtils.isBound(op))
            or ((not asmUtils.isEntityType(self)) and asmUtils.isUnbound(op))));
}

     */

    /*
    public static String springDaoProviderModuleName(Model model) {
        return StringUtils.capitalize(model.getName()) + "DaoModules";
    }

    public static String springDaoProviderModuleImplName(Model model) {
        return customOperationPackageName() + "." + StringUtils.capitalize(model.getName()) + "DaoModules";
    }

    public static String springProviderMethodName(NamedElement namedElement) {
        return "provide__" + namedElementApiFqName(namedElement).replaceAll("\\.", "__");
    }
     */
}
