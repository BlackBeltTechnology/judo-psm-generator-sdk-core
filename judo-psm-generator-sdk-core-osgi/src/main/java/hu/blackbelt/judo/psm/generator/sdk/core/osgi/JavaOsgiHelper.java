package hu.blackbelt.judo.psm.generator.sdk.core.osgi;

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
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferOperation;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.RelationHelper.isRelationOptionalType;
import static hu.blackbelt.judo.psm.generator.sdk.core.internal.wrapper.InternalWrapperHelper.operationsDispatcherWrapperName;

@TemplateHelper
public class JavaOsgiHelper extends StaticMethodValueResolver {

    public static synchronized String getOsgiPrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("osgiPrefix");
    }

    public static String osgiPackageName() {
        return (getOsgiPrefixLocal().equals("") ? "" : getOsgiPrefixLocal() + ".");
    }


    public static String operationsExchangeFunctionsOsgiParentPath(TransferOperation transferOperation) {
        return osgiPackageName().replaceAll("\\.", "/" ) +
                namedElementParentPath((NamedElement) transferOperation.eContainer());
    }

    public static String namedElementOsgiParentPath(NamedElement namedElement) {
        return osgiPackageName().replaceAll("\\.", "/" ) + namedElementParentPath(namedElement);
    }

    public static String namedElementOsgiPackageName(NamedElement namedElement) {
        return osgiPackageName() + namedElementPackageName(namedElement);
    }

    public static String namedElementOsgiFqName(NamedElement namedElement) {
        return namedElementOsgiPackageName(namedElement) + "." + safeName(namedElement.getName());
    }

    /*
    public static String staticQueryNavigationQueryCustomizerOsgiFqName(StaticNavigation staticNavigation) {
        return namedElementOsgiPackageName(staticNavigation) + "." + safeName(staticNavigation.getName() + "QueryCustomizerComponent");
    }
     */

    public static String daoOsgiName(TransferObjectType transferObjectType) {
        return daoName(transferObjectType) + "Component";
    }

    public static String daoOsgiFqName(TransferObjectType transferObjectType) {
        return namedElementOsgiPackageName(transferObjectType) + "." + daoOsgiName(transferObjectType);
    }

    public static String relationQueryCustomizerOsgiName(TransferObjectRelation transferObjectRelation) {
        return relationQueryCustomizerName(transferObjectRelation) + "Component";
    }

    public static String queryCustomizerOsgiName(TransferObjectType transferObjectType) {
        return queryCustomizerName(transferObjectType) + "Component";
    }

    public static String staticQueryNavigationQueryCustomizerOsgiName(StaticNavigation staticNavigation) {
        return staticQueryNavigationQueryCustomizerName(staticNavigation) + "Component";
    }

    public static String staticQueryNavigationOsgiName(StaticNavigation staticNavigation) {
        return staticQueryNavigationName(staticNavigation) + "Component";
    }

    public static String staticQueryNavigationOsgiFqName(StaticNavigation staticNavigation) {
        return namedElementOsgiPackageName(staticNavigation) + "." + staticQueryNavigationOsgiName(staticNavigation);
    }

    public static String staticQueryDataOsgiName(StaticData staticData) {
        return staticQueryDataName(staticData) + "Component";
    }

    public static String staticQueryDataOsgiFqName(StaticData staticData) {
        return namedElementOsgiPackageName(staticData) + "." +  staticQueryDataOsgiName(staticData);
    }

    public static String initializerOsgiName(TransferObjectType initializer) {
        return initializerClassName(initializer) + "Component";
    }

    public static String initializerOsgiFqName(TransferObjectType initializer) {
        return namedElementOsgiPackageName(initializer) + "." + initializerOsgiName(initializer);
    }

    public static String operationsDispatcherWrapperOsgiName(TransferObjectType wrapper) {
        return operationsDispatcherWrapperName(wrapper) + "Component";
    }

    public static String operationsDispatcherWrapperOsgiFqName(TransferObjectType wrapper) {
        return namedElementOsgiPackageName(wrapper) + "." + operationsDispatcherWrapperOsgiName(wrapper);
    }

    public static String operationsExchangeFunctionsOsgiPackageName(TransferOperation transferOperation) {
        return osgiPackageName() + namedElementPackageName((NamedElement) transferOperation.eContainer());
    }
    public static String operationsExchangeFunctionsOsgiName(TransferOperation transferObjectType) {
        return StringUtils.capitalize(safeName(namedElementOriginalName(transferObjectType)) + "ExchangeFunctionsComponent");
    }

    public static String operationsExchangeFunctionsOsgiFqName(TransferOperation transferOperation) {
        return namedElementOsgiPackageName(transferOperation) + "." + operationsExchangeFunctionsOsgiName(transferOperation);
    }

    public static String operationsCapabilityOsgiPackageName(TransferOperation transferOperation) {
        return osgiPackageName() + namedElementPackageName((NamedElement) transferOperation.eContainer());
    }
    public static String operationsCapabilityOsgiParentPath(TransferOperation transferOperation) {
        return osgiPackageName().replaceAll("\\.", "/" ) +
                namedElementParentPath((NamedElement) transferOperation.eContainer());
    }

    public static String operationsCapabilityOsgiName(TransferOperation transferObjectType) {
        return StringUtils.capitalize(safeName(namedElementOriginalName(transferObjectType)) + "Capability");
    }

    public static String operationsCapabilityOsgiFqName(TransferOperation transferOperation) {
        return namedElementOsgiPackageName(transferOperation) + "." + operationsCapabilityOsgiName(transferOperation);
    }


}
