package hu.blackbelt.judo.psm.generator.sdk.core;

import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.derived.PrimitiveAccessor;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.type.*;

import java.util.List;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.NamespaceHelper.fqName;
import static hu.blackbelt.judo.psm.generator.sdk.core.PsmModelHelper.dtoFqName;
import static hu.blackbelt.judo.psm.generator.sdk.core.PsmModelHelper.modelWrapper;

public class AttributeHelper {
    public static List<TransferObjectType> allAttributeTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(TransferObjectTypeHelper::isDao)
                .filter(t -> t.getAttributes().size() > 0)
                .collect(Collectors.toList());
    }

    public static String attributeFilterType(TransferAttribute transferAttribute) {
        if (transferAttribute.getDataType() instanceof NumericType) {
            return "hu.blackbelt.judo.sdk.query.NumberFilter";
        } else if (transferAttribute.getDataType() instanceof StringType) {
            return "hu.blackbelt.judo.sdk.query.StringFilter";
        } else if (transferAttribute.getDataType() instanceof BooleanType) {
            return "hu.blackbelt.judo.sdk.query.BooleanFilter";
        } else if (transferAttribute.getDataType() instanceof DateType) {
            return "hu.blackbelt.judo.sdk.query.DateFilter";
        } else if (transferAttribute.getDataType() instanceof TimestampType) {
            return "hu.blackbelt.judo.sdk.query.TimestampFilter";
        } else if (transferAttribute.getDataType() instanceof TimeType ) {
            return "hu.blackbelt.judo.sdk.query.TimeFilter";
        } else if (transferAttribute.getDataType() instanceof EnumerationType ) {
            return "hu.blackbelt.judo.sdk.query.EnumerationFilter";
        } else {
            return null;
        }
    }

    public static Boolean hasFilterType(TransferAttribute transferAttribute) {
        return attributeFilterType(transferAttribute) != null;
    }

    public static String getAttributeParameterTypeName(TransferAttribute transferAttribute) {
        if (isParametrizedAttribute(transferAttribute)) {
            TransferObjectType parameterType = ((PrimitiveAccessor) transferAttribute.getBinding())
                    .getGetterExpression().getParameterType();
            return dtoFqName(parameterType);
        } else {
            throw new IllegalArgumentException("<ILLEGAL PARAMETER TYPE - "
                    + fqName(((TransferObjectType) transferAttribute.eContainer()).getNamespace(), PsmUtils.NAMESPACE_SEPARATOR, false) + "."
                    + PsmUtils.NAMESPACE_SEPARATOR + transferAttribute.getName());
        }
    }

    public static Boolean isParametrizedAttribute(TransferAttribute transferAttribute) {
        return transferAttribute.getBinding() != null
                && (transferAttribute.getBinding() instanceof PrimitiveAccessor)
                && ((PrimitiveAccessor) transferAttribute.getBinding()).getGetterExpression().getParameterType() != null;
    }

    public static List<TransferAttribute> allAttribute(TransferObjectType transferObjectType) {
        return transferObjectType.getAttributes().stream().filter(a -> !isParametrizedAttribute(a)).collect(Collectors.toList());
    }

}
