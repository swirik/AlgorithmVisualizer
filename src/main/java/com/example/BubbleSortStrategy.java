package com.example;

public class BubbleSortStrategy implements AlgorithmStrategy {
    private final EventQueue queue = new EventQueue();
    private final StepState state = new StepState();

    @Override
    public void plan(int[] initial) {
        queue.clear();
        state.n = initial.length;
        state.i = null; state.j = null; state.phase = "bubble";
        // lines mapping:
        // 0: for i = 0 to n-2
        // 1:   for j = 0 to n-2-i
        // 2:     if a[j] > a[j+1]
        // 3:       swap(a[j], a[j+1])
        // 4:     end if
        // 5:   end for
        // 6: end for

        int[] a = initial.clone();
        queue.add(AlgoEvent.highlightLine(0));
        for (int i = 0; i < a.length - 1; i++) {
            state.i = i;
            queue.add(AlgoEvent.highlightLine(0));
            queue.add(AlgoEvent.log("i = " + i));
            queue.add(AlgoEvent.highlightLine(1));
            for (int j = 0; j < a.length - 1 - i; j++) {
                state.j = j;
                queue.add(AlgoEvent.highlightLine(2));
                queue.add(AlgoEvent.compare(j, j + 1));
                if (a[j] > a[j + 1]) {
                    queue.add(AlgoEvent.highlightLine(3));
                    queue.add(AlgoEvent.log("Swap needed: a[" + j + "]=" + a[j] + " > a[" + (j+1) + "]=" + a[j+1]));
                    queue.add(AlgoEvent.swap(j, j + 1));
                    int t = a[j]; a[j] = a[j+1]; a[j+1] = t;
                } else {
                    queue.add(AlgoEvent.log("No swap: a[" + j + "]=" + a[j] + " <= a[" + (j+1) + "]=" + a[j+1]));
                }
            }
            queue.add(AlgoEvent.highlightLine(5));
        }
        queue.add(AlgoEvent.highlightLine(6));
        queue.add(AlgoEvent.log("Bubble sort: done."));
        state.i = null; state.j = null;
    }

    @Override public AlgoEvent next() { return queue.next(); }
    @Override public void reset() { queue.reset(); }
    @Override public String name() { return "Bubble Sort"; }
    @Override public StepState getState() { return state; }
}
