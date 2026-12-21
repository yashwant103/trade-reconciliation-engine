package com.github.yashwant3.reconengine.reporting;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

public record ReportSummary(
        String runId,
        String status,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        int totalBankTrades,
        int totalClearingTrades,
        int matchedCount,
        int totalBreaks,
        Map<String, Long> breaksByType
) {
    public double matchRatePercent() {
        int totalProcessed = matchedCount + totalBreaks;
        if (totalProcessed == 0) return 0.0;
        return (matchedCount * 100.0) / totalProcessed;
    }

    public Duration duration() {
        if (startedAt == null || completedAt == null) return Duration.ZERO;
        return Duration.between(startedAt, completedAt);
    }
}