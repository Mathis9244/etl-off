package fr.sdv.etloff.etl;

import java.util.Set;

public record ReferenceScanResult(
        Set<String> categories,
        Set<String> marques,
        Set<String> ingredients,
        Set<String> allergenes,
        Set<String> additifs) {
}
