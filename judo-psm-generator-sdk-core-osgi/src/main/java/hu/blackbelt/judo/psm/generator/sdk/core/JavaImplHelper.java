package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.ValueResolver;
import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static hu.blackbelt.judo.psm.generator.sdk.core.JavaApiHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.JavaNamespaceHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.RelationHelper.isRelationOptionalType;
import static hu.blackbelt.judo.psm.generator.sdk.core.StaticNavigationHelper.staticNavigationTransferObjectType;

public class JavaImplHelper implements ValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof TransferObjectRelation) {
            TransferObjectRelation transferObjectRelation = (TransferObjectRelation) context;
            if ("relationTargetTypeEmptyReturnDefinition".equals(name)) {
                return relationTargetTypeEmptyReturnDefinition(transferObjectRelation);
            }
        }

        if (context instanceof NamedElement) {
            NamedElement namedElement = (NamedElement) context;
            if ("namedElementImplParentPath".equals(name)) {
                return namedElementImplParentPath(namedElement);
            } else if ("namedElementImplPackageName".equals(name)) {
                return namedElementImplPackageName(namedElement);
            } else if ("namedElementImplFqName".equals(name)) {
                return namedElementImplFqName(namedElement);
            }
        }
        if (context instanceof StaticNavigation) {
            StaticNavigation staticNavigation = (StaticNavigation) context;
            if ("staticQueryNavigationQueryCustomizerImplFqName".equals(name)) {
                return staticQueryNavigationQueryCustomizerImplFqName(staticNavigation);
            }
        }

        return UNRESOLVED;
    }

    @Override
    public Object resolve(final Object context) {
        return UNRESOLVED;
    }

    @Override
    public Set<Map.Entry<String, Object>> propertySet(Object context) {
        return new HashSet<>();
    }
    public static String implPackageName() {
        return (StoredVariableHelper.getImplPrefixLocal().equals("") ? "" : StoredVariableHelper.getImplPrefixLocal() + ".");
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

    public static String staticQueryDataImplName(StaticData staticData) {
        return staticQueryDataName(staticData) + "Impl";
    }

}
