package fr.sdv.etloff.config;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

@Component
public class ImportJobListener implements JobExecutionListener {

    private static final Logger LOG = LoggerFactory.getLogger(ImportJobListener.class);

    private long memoryAtStartMb;
    private int threadsAtStart;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        memoryAtStartMb = usedMemoryMb();
        threadsAtStart = liveThreadCount();
        LOG.info("Début import — mémoire : {} Mo, threads JVM : {}", memoryAtStartMb, threadsAtStart);
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        long durationMs = Duration.between(jobExecution.getStartTime(), jobExecution.getEndTime()).toMillis();
        long read = jobExecution.getStepExecutions().stream()
                .filter(step -> step.getStepName().startsWith("workerStep"))
                .mapToLong(step -> step.getReadCount())
                .sum();
        long memoryEndMb = usedMemoryMb();
        int threadsEnd = liveThreadCount();

        LOG.info(
                "Import terminé : {} lignes en {} ms ({}) | mémoire : {} Mo (Δ {} Mo) | threads : {} (Δ {})",
                read,
                durationMs,
                jobExecution.getStatus(),
                memoryEndMb,
                memoryEndMb - memoryAtStartMb,
                threadsEnd,
                threadsEnd - threadsAtStart);
    }

    private static long usedMemoryMb() {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        return used / (1024 * 1024);
    }

    private static int liveThreadCount() {
        ThreadMXBean threadMx = ManagementFactory.getThreadMXBean();
        return threadMx.getThreadCount();
    }
}
