package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.ValueResolver;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.DataType;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static hu.blackbelt.judo.psm.generator.sdk.core.JavaNamespaceHelper.fqName;

public class StaticDataHelper implements ValueResolver {
    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof StaticData) {
            StaticData staticData = (StaticData) context;
            if ("staticDataParameterType".equals(name)) {
                return staticDataParameterType(staticData);
            } else if ("isParametrizedStaticData".equals(name)) {
                return isParametrizedStaticData(staticData);
            } else if ("hasParam".equals(name)) {
                return isParametrizedStaticData(staticData);
            } else if ("staticDataType".equals(name)) {
                return staticDataType(staticData);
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

    public static TransferObjectType staticDataParameterType(StaticData staticData) {
        if (isParametrizedStaticData(staticData)) {
            TransferObjectType parameterType = staticData.getGetterExpression().getParameterType();
            return parameterType;
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) staticData.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false)
                    + PsmUtils.NAMESPACE_SEPARATOR + staticData.getName());
        }
    }

    public static boolean isParametrizedStaticData(StaticData staticData) {
        return staticData.getGetterExpression().getParameterType() != null;
    }

    public static DataType staticDataType(StaticData staticData) {
        return staticData.getDataType();
    }


}
