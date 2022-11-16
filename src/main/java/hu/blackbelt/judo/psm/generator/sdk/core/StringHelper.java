package hu.blackbelt.judo.psm.generator.sdk.core;

import com.google.common.base.CaseFormat;

public class StringHelper {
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
        return text.replace("\n", "\n* ");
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


}
