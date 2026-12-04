package com.velorise.cameralockon;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class LocalizationCompletenessTest {

    private static final String[] LOCALES = {"en_us", "de_de", "es_es", "ja_jp", "ru_ru", "zh_cn"};
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();
    private static final Pattern FORMAT_SPEC = Pattern.compile("%(?:\\d+\\$)?[-#+ 0,(]*\\d*(?:\\.\\d+)?[a-zA-Z]");

    private static Map<String, String> loadLang(String locale) {
        String resource = "/assets/camera_lockon/lang/" + locale + ".json";
        InputStream in = LocalizationCompletenessTest.class.getResourceAsStream(resource);
        assertNotNull(in, "Missing language file: " + resource);
        Map<String, String> map = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), MAP_TYPE);
        assertNotNull(map, "Failed to parse JSON: " + resource);
        return map;
    }

    private static List<String> placeholders(String text) {
        List<String> out = new ArrayList<>();
        Matcher m = FORMAT_SPEC.matcher(text);
        while (m.find()) {
            out.add(m.group());
        }
        return out;
    }

    @Test
    void allSixLocalesMatchEnglishKeysAndPlaceholders() {
        Map<String, String> en = loadLang("en_us");
        assertFalse(en.isEmpty(), "en_us.json must not be empty");

        for (String locale : LOCALES) {
            Map<String, String> lang = loadLang(locale);
            Set<String> missing = new TreeSet<>(en.keySet());
            missing.removeAll(lang.keySet());
            assertTrue(missing.isEmpty(), locale + " is missing keys: " + missing);

            Set<String> extra = new TreeSet<>(lang.keySet());
            extra.removeAll(en.keySet());
            assertTrue(extra.isEmpty(), locale + " has orphan keys: " + extra);

            for (Map.Entry<String, String> e : lang.entrySet()) {
                assertNotNull(e.getValue(), locale + " has null value for " + e.getKey());
                assertFalse(e.getValue().isBlank(), locale + " has blank value for " + e.getKey());
                assertEquals(placeholders(en.get(e.getKey())).size(), placeholders(e.getValue()).size(),
                        locale + " placeholder count mismatch for key " + e.getKey());
            }
        }
    }
}
