package hu.blackbelt.judo.psm.generator.sdk.core;

import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import java.util.List;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.PsmModelHelper.modelWrapper;

public class DaoHelper {

    public static List<TransferObjectType> allDaoTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(TransferObjectTypeHelper::isDao)
                .collect(Collectors.toList());
    }

}
