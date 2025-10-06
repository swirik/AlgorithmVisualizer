package com.example;

import java.util.ArrayList;
import java.util.List;

public class HeapifyStrategy implements AlgorithmStrategy {
    private final EventQueue queue = new EventQueue();
    private final StepState state = new StepState();

    @Override
    public void plan(int[] initial) {
        queue.clear();
        state.n = initial.length;
        state.phase = "build-heap";
        state.i = null; state.j = null; state.k = null;

        // Pseudo-code for bottom-up build:
        // n = a.length
        // for i = floor(n/2) - 1 down to 0:
        //    siftDown(i, n)
        // Emits HIGHLIGHT_LINE with conceptual lines:
        // 0: build-heap
        // 1: for i = floor(n/2)-1 .. 0
        // 2:   siftDown(i)
        queue.add(AlgoEvent.highlightLine(0));
        queue.add(AlgoEvent.log("Build max-heap (bottom-up)"));

        int[] a = initial.clone();
        int n = a.length;

        queue.add(AlgoEvent.highlightLine(1));
        for (int i = n / 2 - 1; i >= 0; i--) {
            state.i = i; state.phase = "sift-down";
            queue.add(AlgoEvent.highlightLine(2));
            queue.add(AlgoEvent.log("siftDown(i=" + i + ")"));

            // plan siftDown events
            planSiftDown(a, n, i);
        }

        queue.add(AlgoEvent.log("Heapify complete."));
        state.i = null; state.j = null; state.k = null; state.phase = "done";
    }

    private void planSiftDown(int[] a, int n, int i) {
        int idx = i;
        while (true) {
            int left = 2 * idx + 1;
            int right = 2 * idx + 2;
            int largest = idx;

            if (left < n) {
                // compare idx vs left
                state.j = left; state.k = idx;
                queue.add(AlgoEvent.compare(idx, left));
                if (a[left] > a[largest]) largest = left;
            }
            if (right < n) {
                // compare current largest vs right
                state.j = right; state.k = largest;
                queue.add(AlgoEvent.compare(largest, right));
                if (a[right] > a[largest]) largest = right;
            }

            if (largest != idx) {
                // swap idx <-> largest
                queue.add(AlgoEvent.swap(idx, largest));
                int t = a[idx]; a[idx] = a[largest]; a[largest] = t;
                idx = largest;
                // loop again to ensure heap property downwards
            } else {
                break;
            }
        }
    }

    @Override public AlgoEvent next() { return queue.next(); }
    @Override public void reset() { queue.reset(); }
    @Override public String name() { return "Heapify (Build Max-Heap)"; }
    @Override public StepState getState() { return state; }
}
