package com.github.yashwant3.reconengine;

import com.github.yashwant3.reconengine.persistence.DbConnectionPool;
import com.github.yashwant3.reconengine.reporting.ReportExporter;
import com.github.yashwant3.reconengine.reporting.ReportGenerator;
import com.github.yashwant3.reconengine.reporting.ReportSummary;

public class ReportMain {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: ReportMain <run_id>");
            return;
        }
        String runId = args[0];
        try {
            ReportSummary summary = ReportGenerator.generate(runId);
            ReportExporter.printToConsole(summary);
            var path = ReportExporter.exportToFile(summary);
            System.out.println("Report saved to: " + path.toAbsolutePath());
        } finally {
            DbConnectionPool.close();
        }
    }
}