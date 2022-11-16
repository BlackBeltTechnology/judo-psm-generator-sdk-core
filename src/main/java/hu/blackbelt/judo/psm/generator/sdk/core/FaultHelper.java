package hu.blackbelt.judo.psm.generator.sdk.core;

import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import java.util.List;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.PsmModelHelper.modelWrapper;

public class FaultHelper {
    public static List<TransferObjectType> allFaultTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(TransferObjectTypeHelper::isDao)
                .filter(t -> t.getOperations().stream().filter(o -> o.getBehaviour() == null).count() > 0)
                .collect(Collectors.toList());
    }
}
