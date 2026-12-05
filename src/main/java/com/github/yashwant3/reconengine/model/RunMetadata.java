package com.github.yashwant3.reconengine.model;

public record RunMetadata (
        String runId,
        int totalBankTrades,
        int totalClearingTrades,
        int matchCount,
        int totalBreaks
){}
