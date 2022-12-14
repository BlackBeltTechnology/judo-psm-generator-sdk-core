package hu.blackbelt.judo.psm.generator.sdk.core.api;

import com.github.jknack.handlebars.ValueResolver;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.type.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AttributeHelper implements ValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof TransferAttribute) {
            TransferAttribute transferAttribute = (TransferAttribute) context;
            if ("hasFilterType".equals(name)) {
                return hasFilterType(transferAttribute);
            } else if ("allTransferObjectType".equals(name)) {
                return isParametrizedAttribute(transferAttribute);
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

    public static boolean hasFilterType(TransferAttribute transferAttribute) {
        if (transferAttribute.getDataType() instanceof NumericType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof StringType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof BooleanType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof DateType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof TimestampType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof TimeType) {
            return true;
        } else if (transferAttribute.getDataType() instanceof EnumerationType) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isParametrizedAttribute(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && ((PrimitiveAccessor) transferAttribute.getBinding()).getGetterExpression().getParameterType() != null;
    }

}
