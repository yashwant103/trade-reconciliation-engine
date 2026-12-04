package com.github.yashwant3.reconengine.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Timer;
import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import io.prometheus.client.exporter.PushGateway;

import java.io.IOException;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

public class MetricsRegistry {

    public static final PrometheusMeterRegistry registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

    public static void incrementRowsIngested(String source) {
        Counter.builder("recon_rows_ingested_total")
                .description("Total trade rows successfully parsed")
                .tag("source", source)
                .register(registry)
                .increment();
    }

    public static void incrementDeadLetters(String source) {
        Counter.builder("recon_rows_dead_lettered_total")
                .description("Total trade rows that failed to parse")
                .tag("source", source)
                .register(registry)
                .increment();
    }

    public static void incrementBreak(String breakType) {
        Counter.builder("recon_breaks_found_total")
                .description("Total breaks found, by type")
                .tag("type", breakType)
                .register(registry)
                .increment();
    }

    public static void recordBatchDuration(long millis) {
        Timer.builder("recon_persist_batch_duration_ms")
                .description("Duration of each break-insert batch")
                .register(registry)
                .record(millis, TimeUnit.MILLISECONDS);
    }

    public static void pushToGateway(String jobName, String runId) {
        try {
            PushGateway pg = new PushGateway("localhost:9091");
            pg.pushAdd(registry.getPrometheusRegistry(), jobName,
                    Collections.singletonMap("run_id", runId));
            System.out.println("  Metrics pushed to Pushgateway for job " + jobName);
        } catch (IOException e) {
            System.err.println("  Failed to push metrics to Pushgateway: " + e.getMessage());
        }
    }
}