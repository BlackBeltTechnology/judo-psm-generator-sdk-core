package hu.blackbelt.judo.psm.generator.sdk.core.guice;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.psm.generator.sdk.core.api.StaticMethodValueResolver;
import hu.blackbelt.judo.psm.generator.sdk.core.api.ThreadLocalContextHolder;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.namedElementApiFqName;

public class GuiceHelper extends StaticMethodValueResolver {

    public static synchronized String getGuicePrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("guicePrefix");
    }

    public static String guicePath() {
        return guicePackageName().replaceAll("\\.", "/" );
    }

    public static String guicePackageName() {
        return (getGuicePrefixLocal().equals("") ? "" : getGuicePrefixLocal());
    }

    public static String guiceDaoProviderModuleName(Model model) {
        return StringUtils.capitalize(model.getName()) + "DaoModules";
    }

    public static String guiceProviderMethodName(NamedElement namedElement) {
        return "provide__" + namedElementApiFqName(namedElement).replaceAll("\\.", "__");
    }

}
