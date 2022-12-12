package hu.blackbelt.judo.psm.generator.sdk.core.api;

import com.github.jknack.handlebars.ValueResolver;
import com.google.common.base.CaseFormat;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.github.jknack.handlebars.internal.lang3.StringUtils.*;

public class StringHelper implements ValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof String) {
            if ("firstToUpperCase".equals(name)) {
                return capitalize((String) context);
            } else if ("firstToLowerCase".equals(name)) {
                return uncapitalize((String) context);
            } else if ("lower".equals(name)) {
                return lowerCase((String) context);
            } else if ("upper".equals(name)) {
                return upperCase((String) context);
            } else if ("camelCaseToSnakeCase".equals(name)) {
                return camelCaseToSnakeCase((String) context);
            } else if ("decorateWithAsterisks".equals(name)) {
                return decorateWithAsterisks((String) context);
            } else if ("cleanup".equals(name)) {
                return cleanup((String) context);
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

    public static String lowerCase(String string) {
        return string.toLowerCase();
    }

    public static String upperCase(String string) {
        return string.toUpperCase();
    }

    public static String camelCaseToSnakeCase(String text) {
        return text != null ? CaseFormat.LOWER_CAMEL.to(CaseFormat.UPPER_UNDERSCORE, text) : null;
    }

    public static String decorateWithAsterisks(String text) {
        return text.replace("\n", "\n * ");
    }

    public static boolean notEmpty(String text) {
        return text != null && text.trim().length() > 0;
    }

    public static boolean empty(String text) {
        return text == null || text.trim().length() == 0;
    }

    public static boolean isTrue(String text) {
        return Boolean.parseBoolean(text);
    }

    public static String cleanup(String string) {
        return string.replaceAll("[\\n\\t ]", "");
    }

}
