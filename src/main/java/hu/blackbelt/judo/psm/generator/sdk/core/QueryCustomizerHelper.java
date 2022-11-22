package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;

import static hu.blackbelt.judo.psm.generator.sdk.core.JavaNamespaceHelper.safeName;

public class QueryCustomizerHelper {

    public static String queryCustomizerName(TransferObjectType transferObjectType) {
        return StringUtils.capitalize(safeName(transferObjectType.getName()) + "QueryCustomizer");
    }

}
