package com.example;

public record AlgoEvent(Type type, Integer i, Integer j, Integer line, String msg) {
    public enum Type {
        HIGHLIGHT_LINE, COMPARE, SWAP, LOG,
        MERGE_CREATE_NODE,       // payload: l, r, depth, slot (use i,j as depth, line as slot)
        MERGE_HIGHLIGHT_NODE,    // payload: depth, slot
        MERGE_SET_TEXT,
        WRITE // payload: depth, slot, msg
    }
    public static AlgoEvent mergeCreateNode(int l, int r, int depth, int slot) {
        return new AlgoEvent(Type.MERGE_CREATE_NODE, depth, r, slot, l + ":" + r);
    }
    public static AlgoEvent mergeHighlightNode(int depth, int slot) {
        return new AlgoEvent(Type.MERGE_HIGHLIGHT_NODE, depth, slot, null, null);
    }
    public static AlgoEvent mergeSetText(int depth, int slot, String msg) {
        return new AlgoEvent(Type.MERGE_SET_TEXT, depth, slot, null, msg);
    }


    public static AlgoEvent highlightLine(int line) { return new AlgoEvent(Type.HIGHLIGHT_LINE, null, null, line, null); }
    public static AlgoEvent compare(int i, int j)    { return new AlgoEvent(Type.COMPARE, i, j, null, null); }
    public static AlgoEvent swap(int i, int j)       { return new AlgoEvent(Type.SWAP, i, j, null, null); }
    public static AlgoEvent log(String msg)          { return new AlgoEvent(Type.LOG, null, null, null, msg); }
    public static AlgoEvent write(int index, int value) {
        return new AlgoEvent(Type.WRITE, index, value, null, null);
    }
}
