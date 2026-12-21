package com.github.yashwant3.reconengine.ingestion;

public class TradeParseException extends RuntimeException{
    private final String rawLine;

    public TradeParseException(String rawLine, Throwable cause){
        super("Failed to parse trade line: "+ cause.getMessage(), cause);
        this.rawLine = rawLine;
    }

    public String getRawLine(){
        return rawLine;
    }
}
