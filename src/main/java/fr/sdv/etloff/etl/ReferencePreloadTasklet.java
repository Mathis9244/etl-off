package fr.sdv.etloff.etl;

import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import fr.sdv.etloff.service.ReferenceDataService;

@Component
public class ReferencePreloadTasklet implements Tasklet {

    private final CsvFileAccess csvFileAccess;
    private final ReferenceDataScanner scanner;
    private final ReferenceDataService referenceDataService;

    public ReferencePreloadTasklet(
            CsvFileAccess csvFileAccess,
            ReferenceDataScanner scanner,
            ReferenceDataService referenceDataService) {
        this.csvFileAccess = csvFileAccess;
        this.scanner = scanner;
        this.referenceDataService = referenceDataService;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        ReferenceScanResult scan = scanner.scan(csvFileAccess);
        referenceDataService.bulkLoad(scan);
        return RepeatStatus.FINISHED;
    }
}
