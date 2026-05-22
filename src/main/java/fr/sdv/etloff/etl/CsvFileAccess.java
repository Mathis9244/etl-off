package fr.sdv.etloff.etl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import fr.sdv.etloff.config.EtlProperties;

@Component
public class CsvFileAccess {

    private final Path localPath;
    private final CsvLineIndex lineIndex;

    public CsvFileAccess(ResourceLoader resourceLoader, EtlProperties properties) throws IOException {
        Resource resource = resourceLoader.getResource(properties.getCsvPath());
        if (resource.isFile()) {
            this.localPath = Path.of(resource.getFile().toURI());
        } else {
            this.localPath = Files.createTempFile("open-food-facts-", ".csv");
            try (InputStream in = resource.getInputStream()) {
                Files.copy(in, localPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        }
        this.lineIndex = CsvLineIndex.build(localPath);
    }

    public Path getLocalPath() {
        return localPath;
    }

    public CsvLineIndex getLineIndex() {
        return lineIndex;
    }

    public long getDataLineCount() {
        return lineIndex.getLineCount();
    }
}
