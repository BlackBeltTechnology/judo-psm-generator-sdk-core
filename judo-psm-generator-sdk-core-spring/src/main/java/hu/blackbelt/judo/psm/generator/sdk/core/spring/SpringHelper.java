package hu.blackbelt.judo.psm.generator.sdk.core.spring;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.generator.commons.StaticMethodValueResolver;
import hu.blackbelt.judo.generator.commons.ThreadLocalContextHolder;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.namedElementApiFqName;

@TemplateHelper
public class SpringHelper extends StaticMethodValueResolver {

    public static synchronized String getSpringPrefixLocal() {
        return (String) ThreadLocalContextHolder.getVariable("springPrefix");
    }

    public static String springPath() {
        return springPackageName().replaceAll("\\.", "/" );
    }

    public static String springPackageName() {
        return (getSpringPrefixLocal().equals("") ? "" : getSpringPrefixLocal());
    }

    public static String springDaoProviderModuleName(Model model) {
        return StringUtils.capitalize(model.getName()) + "DaoModules";
    }

    public static String springDaoProviderModuleImplName(Model model) {
        return springPackageName() + "." + StringUtils.capitalize(model.getName()) + "DaoModules";
    }

    public static String springProviderMethodName(NamedElement namedElement) {
        return "provide__" + namedElementApiFqName(namedElement).replaceAll("\\.", "__");
    }

}
