package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.ValueResolver;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.EnumerationType;
import hu.blackbelt.judo.meta.psm.type.Primitive;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static hu.blackbelt.judo.psm.generator.sdk.core.JavaNamespaceHelper.fqName;
import static hu.blackbelt.judo.psm.generator.sdk.core.ModelHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.ModelHelper.allEnumType;

public class StaticNavigationHelper implements ValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof StaticNavigation) {
            StaticNavigation staticNavigation = (StaticNavigation) context;
            if ("staticNavigationTransferObjectType".equals(name)) {
                return staticNavigationTransferObjectType(staticNavigation);
            } else if ("staticNavigationParameterType".equals(name)) {
                return staticNavigationParameterType(staticNavigation);
            } else if ("isParametrizedStaticNavigation".equals(name)) {
                return isParametrizedStaticNavigation(staticNavigation);
            } else if ("hasParam".equals(name)) {
                return isParametrizedStaticNavigation(staticNavigation);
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

    public static TransferObjectType staticNavigationTransferObjectType(StaticNavigation staticNavigation) {
        Model model = getSpecifiedContainer(staticNavigation, Model.class);
        return modelWrapper(model)
                .getStreamOfPsmServiceMappedTransferObjectType()
                .filter(o -> o.getEntityType() == staticNavigation.getTarget())
                .findAny().orElseThrow(() -> new IllegalArgumentException("Could not find TransferObjectType for " + staticNavigation.getName()));
    }

    public static TransferObjectType staticNavigationParameterType(StaticNavigation staticNavigation) {
        if (isParametrizedStaticNavigation(staticNavigation)) {
            TransferObjectType parameterType = staticNavigation.getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(staticNavigation.getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + staticNavigation.getName());
        }
    }


    public static boolean isParametrizedStaticNavigation(StaticNavigation staticNavigation) {
        return staticNavigation.getGetterExpression().getParameterType() != null;
    }


}
