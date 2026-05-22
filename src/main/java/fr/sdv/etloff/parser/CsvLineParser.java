package fr.sdv.etloff.parser;

import fr.sdv.etloff.etl.CsvProductRecord;

public final class CsvLineParser {

    private static final int EXPECTED_FIELDS = 30;

    private CsvLineParser() {
    }

    public static CsvProductRecord parseLine(String line) {
        String[] fields = StringParseHelper.splitPipeLine(line, EXPECTED_FIELDS);
        if (fields.length < EXPECTED_FIELDS) {
            return null;
        }
        CsvProductRecord record = new CsvProductRecord();
        record.setCategorie(trim(fields[0]));
        record.setMarque(trim(fields[1]));
        record.setNom(trim(fields[2]));
        record.setNutritionGradeFr(normalizeGrade(fields[3]));
        record.setIngredientsRaw(trim(fields[4]));
        record.setEnergie100g(parseDouble(fields[5]));
        record.setGraisse100g(parseDouble(fields[6]));
        record.setSucres100g(parseDouble(fields[7]));
        record.setFibres100g(parseDouble(fields[8]));
        record.setProteines100g(parseDouble(fields[9]));
        record.setSel100g(parseDouble(fields[10]));
        record.setVitA100g(parseDouble(fields[11]));
        record.setVitD100g(parseDouble(fields[12]));
        record.setVitE100g(parseDouble(fields[13]));
        record.setVitK100g(parseDouble(fields[14]));
        record.setVitC100g(parseDouble(fields[15]));
        record.setVitB1100g(parseDouble(fields[16]));
        record.setVitB2100g(parseDouble(fields[17]));
        record.setVitPP100g(parseDouble(fields[18]));
        record.setVitB6100g(parseDouble(fields[19]));
        record.setVitB9100g(parseDouble(fields[20]));
        record.setVitB12100g(parseDouble(fields[21]));
        record.setCalcium100g(parseDouble(fields[22]));
        record.setMagnesium100g(parseDouble(fields[23]));
        record.setIron100g(parseDouble(fields[24]));
        record.setFer100g(parseDouble(fields[25]));
        record.setBetaCarotene100g(parseDouble(fields[26]));
        record.setPresenceHuilePalme(parseBoolean(fields[27]));
        record.setAllergenesRaw(trim(fields[28]));
        record.setAdditifsRaw(trim(fields[29]));
        record.setIngredients(ElementParser.parse(record.getIngredientsRaw()));
        record.setAllergenes(ElementParser.parse(record.getAllergenesRaw()));
        record.setAdditifs(ElementParser.parse(record.getAdditifsRaw()));
        return record;
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static String normalizeGrade(String grade) {
        if (grade == null || grade.isBlank()) {
            return null;
        }
        return grade.trim().toUpperCase();
    }

    private static Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        StringBuilder normalized = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!Character.isWhitespace(c)) {
                normalized.append(c == ',' ? '.' : c);
            }
        }
        try {
            return Double.parseDouble(normalized.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Boolean parseBoolean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        return "1".equals(trimmed) || "true".equalsIgnoreCase(trimmed);
    }
}
