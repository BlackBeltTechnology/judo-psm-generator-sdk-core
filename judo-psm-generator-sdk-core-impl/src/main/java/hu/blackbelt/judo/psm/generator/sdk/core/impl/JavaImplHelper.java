package hu.blackbelt.judo.psm.generator.sdk.core.impl;

import com.github.jknack.handlebars.ValueResolver;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.psm.generator.sdk.core.api.StaticMethodValueResolver;
import hu.blackbelt.judo.psm.generator.sdk.core.api.StoredVariableHelper;
import hu.blackbelt.judo.psm.generator.sdk.core.api.ThreadLocalContextHolder;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.RelationHelper.isRelationOptionalType;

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

}
