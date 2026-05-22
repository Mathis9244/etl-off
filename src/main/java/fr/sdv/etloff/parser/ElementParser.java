package fr.sdv.etloff.parser;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ElementParser {

    static final int MAX_NOM_LENGTH = 500;

    private ElementParser() {
    }

    public static List<String> parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        String cleaned = cleanToken(raw);
        if (cleaned.isEmpty()) {
            return List.of();
        }
        Set<String> result = new LinkedHashSet<>();
        for (String part : split(cleaned)) {
            String token = cleanToken(part);
            if (!token.isEmpty()) {
                result.add(token);
            }
        }
        return new ArrayList<>(result);
    }

    static String cleanToken(String value) {
        if (value == null) {
            return "";
        }
        return StringParseHelper.trimToMax(StringParseHelper.cleanWithStringBuilder(value), MAX_NOM_LENGTH);
    }

    private static List<String> split(String text) {
        if (text.indexOf(',') >= 0) {
            List<String> parts = StringParseHelper.splitOnChar(text, ',');
            if (parts.size() == 1 && text.indexOf(';') >= 0) {
                return StringParseHelper.splitOnChar(text, ';');
            }
            return parts;
        }
        if (text.indexOf(';') >= 0) {
            return StringParseHelper.splitOnChar(text, ';');
        }
        if (text.contains(" - ")) {
            return StringParseHelper.splitOnDashSeparator(text);
        }
        if (text.indexOf('-') > 0) {
            return StringParseHelper.splitOnChar(text, '-');
        }
        return List.of(text);
    }
}
