package hu.blackbelt.judo.psm.generator.sdk.core;

import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import java.util.List;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.PsmModelHelper.modelWrapper;

public class DtoHelper {
    public static List<TransferObjectType> allDtoTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .collect(Collectors.toList());
    }

}
