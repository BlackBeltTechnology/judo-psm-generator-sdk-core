package hu.blackbelt.judo.psm.generator.sdk.core.api;

import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.DataType;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.fqName;

@TemplateHelper
public class StaticDataHelper extends StaticMethodValueResolver {
    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof StaticData) {
            StaticData staticData = (StaticData) context;
            if ("hasParam".equals(name)) {
                return isParametrizedStaticData(staticData);
            }
        }
        return super.resolve(context, name);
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
