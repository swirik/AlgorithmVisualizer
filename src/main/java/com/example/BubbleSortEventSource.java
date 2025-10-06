package com.example;

import java.util.ArrayList;
import java.util.List;

public class BubbleSortEventSource {
    private final List<AlgoEvent> events = new ArrayList<>();
    private int cursor = 0;

    public BubbleSortEventSource(int[] initial) {
        // work on a copy so UI changes don’t affect planning
        int[] a = initial.clone();
        int n = a.length;

        events.add(AlgoEvent.highlightLine(0));
        for (int i = 0; i < n - 1; i++) {
            events.add(AlgoEvent.highlightLine(0)); // line: for i
            events.add(AlgoEvent.log("i = " + i));
            events.add(AlgoEvent.highlightLine(1)); // line: for j
            for (int j = 0; j < n - 1 - i; j++) {
                events.add(AlgoEvent.highlightLine(2)); // line: if
                events.add(AlgoEvent.compare(j, j + 1));
                if (a[j] > a[j + 1]) {
                    events.add(AlgoEvent.highlightLine(3)); // line: swap
                    events.add(AlgoEvent.log("Swap needed at j=" + j + " (" + a[j] + " > " + a[j+1] + ")"));
                    events.add(AlgoEvent.swap(j, j + 1));

                    // update our planning array
                    int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t;
                } else {
                    events.add(AlgoEvent.log("No swap at j=" + j + " (" + a[j] + " <= " + a[j+1] + ")"));
                }
            }
            events.add(AlgoEvent.highlightLine(5)); // end inner
        }
        events.add(AlgoEvent.highlightLine(6)); // end outer
        events.add(AlgoEvent.log("Bubble sort demo: done."));
    }

    public AlgoEvent next() {
        if (cursor >= events.size()) return null;
        return events.get(cursor++);
    }

    public void reset() { cursor = 0; }
}
