package hu.blackbelt.judo.psm.generator.sdk.core.impl;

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

import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.ThreadLocalContextHolder;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.RelationHelper.isRelationOptionalType;

@TemplateHelper
public class JavaImplHelper extends StaticMethodValueResolver {

    public static synchronized String getImplPrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("implPrefix");
    }

    public static String implPackageName() {
        return (getImplPrefixLocal().equals("") ? "" : getImplPrefixLocal() + ".");
    }

    public static String namedElementImplParentPath(NamedElement namedElement) {
        return implPackageName().replaceAll("\\.", "/" ) + namedElementParentPath(namedElement);
    }

    public static String namedElementImplPackageName(NamedElement namedElement) {
        return implPackageName() + namedElementPackageName(namedElement);
    }

    public static String relationTargetTypeEmptyReturnDefinition(TransferObjectRelation transferObjectRelation) {
        String relatedType = "null";
        if (transferObjectRelation.isCollection()) {
            relatedType = "new java.util.ArrayList()";
        } else if (isRelationOptionalType(transferObjectRelation)) {
            relatedType = "java.util.Optional.empty()";
        }
        return relatedType;
    }

    public static String namedElementImplFqName(NamedElement namedElement) {
        return namedElementImplPackageName(namedElement) + "." + safeName(namedElement.getName());
    }

    public static String staticQueryNavigationQueryCustomizerImplFqName(StaticNavigation staticNavigation) {
        return namedElementImplPackageName(staticNavigation) + "." + safeName(staticNavigation.getName() + "QueryCustomizerImpl");
    }

    public static String daoImplName(TransferObjectType transferObjectType) {
        return daoName(transferObjectType) + "Impl";
    }

    public static String daoImplFqName(TransferObjectType transferObjectType) {
        return namedElementImplPackageName(transferObjectType) + "." + daoImplName(transferObjectType);
    }

    public static String relationQueryCustomizerImplName(TransferObjectRelation transferObjectRelation) {
        return relationQueryCustomizerName(transferObjectRelation) + "Impl";
    }

    public static String queryCustomizerImplName(TransferObjectType transferObjectType) {
        return queryCustomizerName(transferObjectType) + "Impl";
    }

    public static String staticQueryNavigationQueryCustomizerImplName(StaticNavigation staticNavigation) {
        return staticQueryNavigationQueryCustomizerName(staticNavigation) + "Impl";
    }

    public static String staticQueryNavigationImplName(StaticNavigation staticNavigation) {
        return staticQueryNavigationName(staticNavigation) + "Impl";
    }

    public static String staticQueryNavigationImplFqName(StaticNavigation staticNavigation) {
        return namedElementImplPackageName(staticNavigation) + "." + staticQueryNavigationImplName(staticNavigation);
    }

    public static String staticQueryDataImplName(StaticData staticData) {
        return staticQueryDataName(staticData) + "Impl";
    }

    public static String staticQueryDataImplFqName(StaticData staticData) {
        return namedElementImplPackageName(staticData) + "." +  staticQueryDataImplName(staticData);
    }

    public static String initializerImplName(TransferObjectType initializer) {
        return initializerClassName(initializer) + "Impl";
    }

    public static String initializerImplFqName(TransferObjectType initializer) {
        return namedElementImplPackageName(initializer) + "." + initializerClassName(initializer) + "Impl";
    }

}
