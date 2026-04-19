package com.pipeline.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

/**
 * Publishes batch metrics to Micrometer (CloudWatch, Datadog, or Prometheus).
 * Mirrors the CloudWatch observability pattern used in production at Humana.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class BatchMetrics {

    private final MeterRegistry meterRegistry;

    public void recordStepCompletion(String stepName, long recordCount, Instant start, Instant end) {
        if (start == null || end == null) return;

        long durationMs = Duration.between(start, end).toMillis();

        meterRegistry.counter("batch.step.records.processed", "step", stepName)
                     .increment(recordCount);

        meterRegistry.timer("batch.step.duration", "step", stepName)
                     .record(durationMs, TimeUnit.MILLISECONDS);

        double throughput = durationMs > 0 ? (recordCount * 1000.0) / durationMs : 0;
        meterRegistry.gauge("batch.step.throughput.records_per_sec",
                io.micrometer.core.instrument.Tags.of("step", stepName), throughput);

        log.info("Step [{}] processed {} records in {}ms ({:.1f} rec/s)",
                stepName, recordCount, durationMs, throughput);
    }

    public void recordJobCompletion(JobExecution execution) {
        String status = execution.getStatus().name();
        meterRegistry.counter("batch.job.completions", "status", status).increment();
        log.info("Job [{}] finished with status={}", execution.getJobInstance().getJobName(), status);
    }
}
