package com.github.yashwant3.reconengine.reporting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

public class ReportExporter {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Path REPORT_DIR = Paths.get("data", "reports");

    public static String formatText(ReportSummary s) {
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(60)).append("\n");
        sb.append("Reconciliation Report\n");
        sb.append("=".repeat(60)).append("\n");
        sb.append(String.format("Run ID:        %s%n", s.runId()));
        sb.append(String.format("Status:        %s%n", s.status()));
        sb.append(String.format("Started:       %s%n", s.startedAt() != null ? s.startedAt().format(FMT) : "N/A"));
        sb.append(String.format("Completed:     %s%n", s.completedAt() != null ? s.completedAt().format(FMT) : "N/A"));
        sb.append(String.format("Duration:      %d.%03ds%n", s.duration().toSeconds(), s.duration().toMillisPart()));
        sb.append("-".repeat(60)).append("\n");
        sb.append(String.format("Bank trades:      %,d%n", s.totalBankTrades()));
        sb.append(String.format("Clearing trades:  %,d%n", s.totalClearingTrades()));
        sb.append(String.format("Matched:          %,d (%.2f%%)%n", s.matchedCount(), s.matchRatePercent()));
        sb.append(String.format("Total breaks:     %,d%n", s.totalBreaks()));
        sb.append("-".repeat(60)).append("\n");
        sb.append("Breaks by type:\n");
        for (var entry : s.breaksByType().entrySet()) {
            sb.append(String.format("  %-22s %,8d%n", entry.getKey(), entry.getValue()));
        }
        sb.append("=".repeat(60)).append("\n");
        return sb.toString();
    }

    public static void printToConsole(ReportSummary s) {
        System.out.println(formatText(s));
    }

    public static Path exportToFile(ReportSummary s) {
        try {
            Files.createDirectories(REPORT_DIR);
            Path file = REPORT_DIR.resolve(s.runId() + "_report.txt");
            Files.writeString(file, formatText(s));
            return file;
        } catch (IOException e) {
            throw new RuntimeException("Failed to export report for run " + s.runId(), e);
        }
    }
}