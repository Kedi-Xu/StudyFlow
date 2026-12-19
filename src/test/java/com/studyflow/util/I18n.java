package com.studyflow.util;

import javafx.util.StringConverter;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.prefs.Preferences;

public final class I18n {

    public enum Language {
        ENGLISH,
        CHINESE
    }

    private static final Properties CHINESE = new Properties();

    private static final Preferences PREFERENCES =
            Preferences.userNodeForPackage(I18n.class);

    private static Language currentLanguage = loadLanguage();

    static {
        try (InputStream input = I18n.class
                .getResourceAsStream("/i18n/zh_CN.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Chinese language resource not found."
                );
            }

            CHINESE.load(new InputStreamReader(
                    input, StandardCharsets.UTF_8));

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to load language resources.", e);
        }
    }

    private I18n() {
    }

    private static Language loadLanguage() {
        String value = PREFERENCES.get(
                "language", Language.ENGLISH.name());

        try {
            return Language.valueOf(value);
        } catch (IllegalArgumentException e) {
            return Language.ENGLISH;
        }
    }

    public static Language getLanguage() {
        return currentLanguage;
    }

    public static void setLanguage(Language language) {
        currentLanguage = language;
        PREFERENCES.put("language", language.name());
    }

    public static String tr(String englishText) {
        return translate(currentLanguage, englishText);
    }

    public static String translate(Language language,
                                   String englishText) {

        if (language == Language.CHINESE) {
            return CHINESE.getProperty(
                    englishText, englishText);
        }

        return englishText;
    }

    public static <E extends Enum<E>>
    StringConverter<E> enumConverter(Class<E> enumClass) {

        return new StringConverter<>() {

            @Override
            public String toString(E value) {
                return value == null ? "" : tr(value.name());
            }

            @Override
            public E fromString(String text) {

                if (text == null || text.isBlank()) {
                    return null;
                }

                for (E value : enumClass.getEnumConstants()) {
                    if (value.name().equals(text)
                            || tr(value.name()).equals(text)) {
                        return value;
                    }
                }

                throw new IllegalArgumentException(
                        "Invalid enum value: " + text);
            }
        };
    }
}