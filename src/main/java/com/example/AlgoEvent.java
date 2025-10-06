package com.example;

public record AlgoEvent(Type type, Integer i, Integer j, Integer line, String msg) {
    public enum Type {
        HIGHLIGHT_LINE,   // payload: line
        COMPARE,          // payload: i, j
        SWAP,             // payload: i, j
        LOG               // payload: msg
    }

    public static AlgoEvent highlightLine(int line) { return new AlgoEvent(Type.HIGHLIGHT_LINE, null, null, line, null); }
    public static AlgoEvent compare(int i, int j)    { return new AlgoEvent(Type.COMPARE, i, j, null, null); }
    public static AlgoEvent swap(int i, int j)       { return new AlgoEvent(Type.SWAP, i, j, null, null); }
    public static AlgoEvent log(String msg)          { return new AlgoEvent(Type.LOG, null, null, null, msg); }
}
