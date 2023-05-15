package hu.blackbelt.judo.psm.generator.sdk.core.spring;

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
import hu.blackbelt.judo.generator.commons.*;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.derived.*;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.*;

@TemplateHelper
public class SpringHelper extends StaticMethodValueResolver {

    public static synchronized String getSpringPrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("springPrefix");
    }

    public static String springPath() {
        return springPackageName().replaceAll("\\.", "/");
    }

    public static String springPackageName() {
        return (getSpringPrefixLocal().equals("") ? "" : getSpringPrefixLocal());
    }

    public static String springDaoProviderModuleName(Model model) {
        return StringUtils.capitalize(model.getName()) + "DaoModules";
    }

    public static String springDaoProviderModuleImplName(Model model) {
        return springPackageName() + "." + StringUtils.capitalize(model.getName()) + "DaoModules";
    }

    public static String springProviderDaoMethodName(TransferObjectType transferObjectType) {
        return "provide__" + daoFqName(transferObjectType).replaceAll("\\.", "__");
    }

    public static String springProviderQueryNavigationMethodName(StaticNavigation staticNavigation) {
        return "provide__" + staticQueryNavigationFqName(staticNavigation).replaceAll("\\.", "__");
    }

    public static String springProviderQueryDataMethodName(StaticData staticData) {
        return "provide__" + staticQueryDataFqName(staticData).replaceAll("\\.", "__");
    }

}
