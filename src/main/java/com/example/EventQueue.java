package com.example;

import java.util.ArrayList;
import java.util.List;

public class EventQueue {
    private final List<AlgoEvent> list = new ArrayList<>();
    private int cursor = 0;

    public void add(AlgoEvent e) { if (e != null) list.add(e); }
    public void addAll(List<AlgoEvent> evts) { list.addAll(evts); }

    public AlgoEvent next() {
        if (cursor >= list.size()) return null;
        return list.get(cursor++);
    }

    public void clear() { list.clear(); cursor = 0; }
    public void reset() { cursor = 0; }
    public boolean isEmpty() { return list.isEmpty(); }
}
