package fr.sdv.etloff.etl;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import fr.sdv.etloff.parser.CsvLineParser;

@Component
public class ReferenceDataScanner {

    public ReferenceScanResult scan(CsvFileAccess csvFileAccess) throws Exception {
        Set<String> categories = new HashSet<>();
        Set<String> marques = new HashSet<>();
        Set<String> ingredients = new HashSet<>();
        Set<String> allergenes = new HashSet<>();
        Set<String> additifs = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(
                csvFileAccess.getLocalPath(), StandardCharsets.UTF_8)) {
            reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                CsvProductRecord record = CsvLineParser.parseLine(line);
                if (record == null) {
                    continue;
                }
                addIfPresent(categories, record.getCategorie());
                addIfPresent(marques, record.getMarque());
                addAll(ingredients, record.getIngredients());
                addAll(allergenes, record.getAllergenes());
                addAll(additifs, record.getAdditifs());
            }
        }
        return new ReferenceScanResult(categories, marques, ingredients, allergenes, additifs);
    }

    private static void addIfPresent(Set<String> target, String value) {
        if (value != null && !value.isBlank()) {
            target.add(value.trim());
        }
    }

    private static void addAll(Set<String> target, List<String> values) {
        if (values == null) {
            return;
        }
        for (String value : values) {
            addIfPresent(target, value);
        }
    }
}
