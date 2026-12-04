//package com.github.yashwant3.reconengine.matching;
//
//import com.github.yashwant3.reconengine.model.Break;
//import com.github.yashwant3.reconengine.model.Trade;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//
//public class MatchingEngine {
//
//    public static MatchResult match(Map<String,Trade> bankMap, Map<String,Trade> clearingMap){
//
//        List<Break> breaks= new ArrayList<>();
//        int matchedCount=0;
//
//        for(Map.Entry<String,Trade> entry : bankMap.entrySet()){
//            String tradeId = entry.getKey();
//            Trade bankTrade= entry.getValue();
//            Trade clearingTrade= clearingMap.remove(tradeId);// pull + remove in one step
//
//            if(clearingTrade == null){
//                breaks.add(new Break(
//                        tradeId, Break.BreakType.MISSING_IN_CLEARING,
//                        bankTrade.price(),null,
//                        bankTrade.quantity(),null
//                ));
//                continue;
//            }
//            Break mismatch = BreakDetector.detect(bankTrade, clearingTrade);
//            if(mismatch != null){
//                breaks.add(mismatch);
//            }else{
//                matchedCount++;
//            }
//        }
//
//        // whatever's left in clearingMap was never claimed by a bank trade
//        for(Map.Entry<String,Trade> entry : clearingMap.entrySet()){
//            Trade clearingTrade = entry.getValue();
//            breaks.add(new Break(
//                    entry.getKey(), Break.BreakType.MISSING_IN_BANK,
//                    null,clearingTrade.price(),
//                    null, clearingTrade.quantity()
//            ));
//        }
//        return new MatchResult(matchedCount,breaks);
//    }
//}

package com.github.yashwant3.reconengine.matching;

import com.github.yashwant3.reconengine.metrics.MetricsRegistry;
import com.github.yashwant3.reconengine.model.Break;
import com.github.yashwant3.reconengine.model.Trade;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MatchingEngine {

    public static MatchResult match(Map<String, Trade> bankMap, Map<String, Trade> clearingMap) {
        List<Break> breaks = new ArrayList<>();
        int matchedCount = 0;

        for (Map.Entry<String, Trade> entry : bankMap.entrySet()) {
            String tradeId = entry.getKey();
            Trade bankTrade = entry.getValue();
            Trade clearingTrade = clearingMap.remove(tradeId);

            if (clearingTrade == null) {
                breaks.add(new Break(
                        tradeId, Break.BreakType.MISSING_IN_CLEARING,
                        bankTrade.price(), null,
                        bankTrade.quantity(), null
                ));
                MetricsRegistry.incrementBreak("MISSING_IN_CLEARING");
                continue;
            }

            Break mismatch = BreakDetector.detect(bankTrade, clearingTrade);
            if (mismatch != null) {
                breaks.add(mismatch);
                MetricsRegistry.incrementBreak(mismatch.type().name());
            } else {
                matchedCount++;
            }
        }

        for (Map.Entry<String, Trade> entry : clearingMap.entrySet()) {
            Trade clearingTrade = entry.getValue();
            breaks.add(new Break(
                    entry.getKey(), Break.BreakType.MISSING_IN_BANK,
                    null, clearingTrade.price(),
                    null, clearingTrade.quantity()
            ));
            MetricsRegistry.incrementBreak("MISSING_IN_BANK");
        }

        return new MatchResult(matchedCount, breaks);
    }
}