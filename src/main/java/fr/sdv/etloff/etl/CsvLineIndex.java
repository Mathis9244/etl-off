package fr.sdv.etloff.etl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CsvLineIndex {

    private final long[] lineStartOffsets;

    private CsvLineIndex(long[] lineStartOffsets) {
        this.lineStartOffsets = lineStartOffsets;
    }

    public static CsvLineIndex build(Path csvPath) throws IOException {
        byte[] fileBytes = Files.readAllBytes(csvPath);
        int pos = skipLine(fileBytes, 0);
        long[] offsets = new long[16_384];
        int count = 0;
        while (pos < fileBytes.length) {
            if (count == offsets.length) {
                long[] bigger = new long[offsets.length * 2];
                System.arraycopy(offsets, 0, bigger, 0, count);
                offsets = bigger;
            }
            offsets[count++] = pos;
            pos = skipLine(fileBytes, pos);
        }
        long[] trimmed = new long[count];
        System.arraycopy(offsets, 0, trimmed, 0, count);
        return new CsvLineIndex(trimmed);
    }

    public long getLineCount() {
        return lineStartOffsets.length;
    }

    /** Numéro de ligne données 1-based (1 = première ligne après l'en-tête). */
    public long getStartOffset(long lineNumber) {
        return lineStartOffsets[(int) lineNumber - 1];
    }

    private static int skipLine(byte[] bytes, int start) {
        int i = start;
        while (i < bytes.length && bytes[i] != '\n') {
            i++;
        }
        if (i < bytes.length) {
            i++;
        }
        return i;
    }
}
