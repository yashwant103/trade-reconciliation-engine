package com.github.yashwant3.reconengine;

import com.github.yashwant3.reconengine.checkpoint.CheckpointManager;
import com.github.yashwant3.reconengine.checkpoint.CheckpointState;
import com.github.yashwant3.reconengine.ingestion.CsvFileReader;
import com.github.yashwant3.reconengine.matching.MatchingEngine;
import com.github.yashwant3.reconengine.matching.MatchResult;
import com.github.yashwant3.reconengine.metrics.MetricsRegistry;
import com.github.yashwant3.reconengine.model.RunMetadata;
import com.github.yashwant3.reconengine.model.Trade;
import com.github.yashwant3.reconengine.persistence.BreakRepository;
import com.github.yashwant3.reconengine.persistence.DbConnectionPool;
import com.github.yashwant3.reconengine.persistence.RunRepository;
import com.github.yashwant3.reconengine.recovery.RecoveryManager;
import com.github.yashwant3.reconengine.reporting.ReportSummary;
import com.github.yashwant3.reconengine.util.DeadLetterLogger;
import com.github.yashwant3.reconengine.reporting.ReportExporter;
import com.github.yashwant3.reconengine.reporting.ReportGenerator;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        Path bankPath = Paths.get("data", "internal_ledger_sample.csv");
        Path clearingPath = Paths.get("data", "clearinghouse_sample.csv");

        String runId;
        int resumeFromBatch;

        Optional<String> incompleteRun = RecoveryManager.findIncompleteRun();
        if (incompleteRun.isPresent()) {
            runId = incompleteRun.get();
            CheckpointState checkpoint = CheckpointManager.load(runId);
            resumeFromBatch = checkpoint.lastCommittedBatch() + 1;
            System.out.println("Found incomplete run " + runId + " — resuming from batch " + resumeFromBatch);
        } else {
            runId = UUID.randomUUID().toString();
            resumeFromBatch = 0;
            RunRepository.startRun(runId);
            System.out.println("Starting new run: " + runId);
        }

        long start = System.nanoTime();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {

            CompletableFuture<Map<String, Trade>> bankFuture = CompletableFuture.supplyAsync(
                    () -> CsvFileReader.readTradesConcurrently(bankPath, Trade.Source.BANK), executor);
            CompletableFuture<Map<String, Trade>> clearingFuture = CompletableFuture.supplyAsync(
                    () -> CsvFileReader.readTradesConcurrently(clearingPath, Trade.Source.CLEARINGHOUSE), executor);

            Map<String, Trade> bankMap = bankFuture.join();
            Map<String, Trade> clearingMap = clearingFuture.join();
            int bankCount = bankMap.size();
            int clearingCount = clearingMap.size();

            long ingestEnd = System.nanoTime();
            System.out.printf("Ingestion time: %.2f ms%n", (ingestEnd - start) / 1_000_000.0);

            MatchResult result = MatchingEngine.match(bankMap, clearingMap);
            long matchEnd = System.nanoTime();
            System.out.printf("Matching time: %.2f ms%n", (matchEnd - ingestEnd) / 1_000_000.0);

            result.printSummary();

            long persistStart = System.nanoTime();
            BreakRepository.saveAll(runId, result.breaks(), resumeFromBatch);
            long persistEnd = System.nanoTime();
            System.out.printf("Persistence time: %.2f ms for %d breaks%n",
                    (persistEnd - persistStart) / 1_000_000.0, result.breaks().size());

            RunRepository.completeRun(new RunMetadata(
                    runId, bankCount, clearingCount, result.matchCount(), result.breaks().size()
            ));
            ReportSummary summary = ReportGenerator.generate(runId);
            ReportExporter.printToConsole(summary);
            var reportPath = ReportExporter.exportToFile(summary);
            System.out.println("Report saved to: " + reportPath.toAbsolutePath());

            CheckpointManager.delete(runId);
            MetricsRegistry.pushToGateway("reconciliation_engine", runId);

            System.out.println("Run " + runId + " persisted successfully.");
        } finally {
            DeadLetterLogger.closeAll();
            DbConnectionPool.close();
        }
    }
}