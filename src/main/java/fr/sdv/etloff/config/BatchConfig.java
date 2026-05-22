package fr.sdv.etloff.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import fr.sdv.etloff.domain.Produit;
import fr.sdv.etloff.etl.CsvFileAccess;
import fr.sdv.etloff.etl.LineRangePartitioner;
import fr.sdv.etloff.etl.OpenFoodFactsProcessor;
import fr.sdv.etloff.etl.PartitionedCsvLineReader;
import fr.sdv.etloff.etl.ReferencePreloadTasklet;
import jakarta.persistence.EntityManagerFactory;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

    @Bean
    public JpaItemWriter<Produit> produitWriter(EntityManagerFactory entityManagerFactory) {
        return new JpaItemWriterBuilder<Produit>()
                .entityManagerFactory(entityManagerFactory)
                .usePersist(true)
                .build();
    }

    @Bean
    @StepScope
    public PartitionedCsvLineReader partitionedCsvLineReader(
            CsvFileAccess csvFileAccess,
            @Value("#{stepExecutionContext['startLine']}") long startLine,
            @Value("#{stepExecutionContext['endLine']}") long endLine,
            @Value("#{stepExecutionContext['startByte']}") long startByte) {
        return new PartitionedCsvLineReader(
                csvFileAccess.getLocalPath(), startLine, endLine, startByte);
    }

    @Bean
    public Step preloadReferencesStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ReferencePreloadTasklet tasklet) {
        return new StepBuilder("preloadReferencesStep", jobRepository)
                .tasklet(tasklet, transactionManager)
                .build();
    }

    @Bean
    public Step workerStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            PartitionedCsvLineReader reader,
            OpenFoodFactsProcessor processor,
            JpaItemWriter<Produit> writer,
            EtlProperties properties) {
        return new StepBuilder("workerStep", jobRepository)
                .<String, Produit>chunk(properties.getChunkSize(), transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    @Bean
    public LineRangePartitioner lineRangePartitioner(CsvFileAccess csvFileAccess, EtlProperties properties) {
        return new LineRangePartitioner(csvFileAccess.getLineIndex(), properties.getGridSize());
    }

    @Bean
    public Step masterStep(
            JobRepository jobRepository,
            Step workerStep,
            LineRangePartitioner partitioner,
            EtlProperties properties,
            @Qualifier("batchPartitionTaskExecutor") AsyncTaskExecutor taskExecutor) {
        return new StepBuilder("masterStep", jobRepository)
                .partitioner(workerStep.getName(), partitioner)
                .step(workerStep)
                .gridSize(properties.getGridSize())
                .taskExecutor(taskExecutor)
                .build();
    }

    @Bean
    public Job importOpenFoodFactsJob(
            JobRepository jobRepository,
            Step preloadReferencesStep,
            Step masterStep,
            ImportJobListener importJobListener) {
        return new JobBuilder("importOpenFoodFactsJob", jobRepository)
                .listener(importJobListener)
                .start(preloadReferencesStep)
                .next(masterStep)
                .build();
    }
}
