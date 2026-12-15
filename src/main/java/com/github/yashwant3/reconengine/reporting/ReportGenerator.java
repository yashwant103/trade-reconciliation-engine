package com.github.yashwant3.reconengine.reporting;

import com.github.yashwant3.reconengine.persistence.DbConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportGenerator {

    public static ReportSummary generate(String runId) {
        RunInfo runInfo = fetchRunInfo(runId);
        Map<String, Long> breaksByType = fetchBreaksByType(runId);

        return new ReportSummary(
                runId,
                runInfo.status(),
                runInfo.startedAt(),
                runInfo.completedAt(),
                runInfo.totalBankTrades(),
                runInfo.totalClearingTrades(),
                runInfo.matchedCount(),
                runInfo.totalBreaks(),
                breaksByType
        );
    }

    private static RunInfo fetchRunInfo(String runId) {
        String sql = """
            SELECT status, started_at, completed_at, total_bank_trades,
                   total_clearing_trades, matched_count, total_breaks
            FROM runs WHERE run_id = ?
            """;

        try (Connection conn = DbConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, runId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new RuntimeException("No run found with run_id " + runId);
                }
                return new RunInfo(
                        rs.getString("status"),
                        rs.getTimestamp("started_at") != null ? rs.getTimestamp("started_at").toLocalDateTime() : null,
                        rs.getTimestamp("completed_at") != null ? rs.getTimestamp("completed_at").toLocalDateTime() : null,
                        rs.getInt("total_bank_trades"),
                        rs.getInt("total_clearing_trades"),
                        rs.getInt("matched_count"),
                        rs.getInt("total_breaks")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch run info for " + runId, e);
        }
    }

    private static Map<String, Long> fetchBreaksByType(String runId) {
        String sql = "SELECT break_type, COUNT(*) AS cnt FROM breaks WHERE run_id = ? GROUP BY break_type ORDER BY break_type";
        Map<String, Long> result = new LinkedHashMap<>();
        try (Connection conn = DbConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, runId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("break_type"), rs.getLong("cnt"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch break breakdown for " + runId, e);
        }
        return result;
    }

    private record RunInfo(String status, LocalDateTime startedAt, LocalDateTime completedAt,
                           int totalBankTrades, int totalClearingTrades, int matchedCount, int totalBreaks) {}
}