package com.github.yashwant3.reconengine.matching;

import com.github.yashwant3.reconengine.model.Break;

import java.util.List;

public record MatchResult (int matchCount, List<Break> breaks){
    public long countByType(Break.BreakType type){
        return breaks.stream().filter(b -> b.type() == type).count();
    }
    public void printSummary(){
        System.out.println("=== Reconciliation Summary ===");
        System.out.println("Matched trades: "+matchCount);
        System.out.println("Total breaks:   "+ breaks.size());
        for(Break.BreakType type : Break.BreakType.values()){
            System.out.println("  "+ type+ ": "+ countByType(type));
        }
    }
}
