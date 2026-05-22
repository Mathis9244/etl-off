package fr.sdv.etloff.parser;

import java.util.ArrayList;
import java.util.List;

public final class StringParseHelper {

    private StringParseHelper() {
    }

    // découpe sur | sans passer par split()
    public static String[] splitPipeLine(String line, int minFields) {
        if (line == null) {
            return new String[0];
        }
        String[] fields = new String[minFields];
        int fieldIndex = 0;
        int start = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '|') {
                if (fieldIndex < minFields) {
                    fields[fieldIndex++] = line.substring(start, i);
                }
                start = i + 1;
            }
        }
        if (fieldIndex < minFields) {
            fields[fieldIndex++] = line.substring(start);
        }
        if (fieldIndex < minFields) {
            String[] trimmed = new String[fieldIndex];
            System.arraycopy(fields, 0, trimmed, 0, fieldIndex);
            return trimmed;
        }
        return fields;
    }

    public static List<String> splitOnChar(String text, char separator) {
        List<String> parts = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return parts;
        }
        StringBuilder token = new StringBuilder(text.length() / 4 + 8);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == separator) {
                parts.add(token.toString());
                token.setLength(0);
            } else {
                token.append(c);
            }
        }
        parts.add(token.toString());
        return parts;
    }

    // additifs du type "E500 - carbonates de sodium"
    public static List<String> splitOnDashSeparator(String text) {
        List<String> parts = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return parts;
        }
        String marker = " - ";
        StringBuilder token = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            if (i + marker.length() <= text.length()
                    && text.regionMatches(i, marker, 0, marker.length())) {
                parts.add(token.toString());
                token.setLength(0);
                i += marker.length();
            } else {
                token.append(text.charAt(i));
                i++;
            }
        }
        parts.add(token.toString());
        return parts;
    }

    public static String cleanWithStringBuilder(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        String withoutParens = removeParentheses(value);
        String withoutPercent = removePercentages(withoutParens);
        return removeSpecialChars(withoutPercent);
    }

    private static String removeParentheses(String value) {
        StringBuilder out = new StringBuilder(value.length());
        int depth = 0;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                if (depth > 0) {
                    depth--;
                }
            } else if (depth == 0) {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String removePercentages(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) != '%') {
                out.append(value.charAt(i));
                continue;
            }
            while (out.length() > 0) {
                char last = out.charAt(out.length() - 1);
                if (Character.isDigit(last) || last == '.' || last == ',') {
                    out.setLength(out.length() - 1);
                } else if (last == ' ') {
                    out.setLength(out.length() - 1);
                } else {
                    break;
                }
            }
        }
        return out.toString().trim();
    }

    private static String removeSpecialChars(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != '*' && c != '_' && c != '"' && c != '\'') {
                out.append(c);
            }
        }
        return out.toString().trim();
    }

    public static String trimToMax(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.length() <= maxLength) {
            return trimmed;
        }
        return trimmed.substring(0, maxLength).trim();
    }
}
