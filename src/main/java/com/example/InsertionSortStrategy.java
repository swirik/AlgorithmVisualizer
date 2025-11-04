package com.example;

public class InsertionSortStrategy implements AlgorithmStrategy {

    private final EventQueue queue = new EventQueue();
    private final StepState state = new StepState();

    @Override
    public void plan(int[] arr) {
        queue.clear();

        int n = arr.length;
        state.n = n;
        state.phase = "insertion";
        int[] a = arr.clone();

        // Lines:
        // 0: for i = 1 to n-1
        // 1:   key = a[i]
        // 2:   j = i - 1
        // 3:   while j >= 0 and a[j] > key
        // 4:       a[j + 1] = a[j]
        // 5:       j = j - 1
        // 6:   a[j + 1] = key

        queue.add(AlgoEvent.highlightLine(0));

        for (int i = 1; i < n; i++) {
            state.i = i;
            int key = a[i];
            int j = i - 1;

            queue.add(AlgoEvent.log("Pass " + i + ": key = " + key));
            queue.add(AlgoEvent.highlightLine(1));

            // Compare key backward through sorted part
            while (j >= 0 && a[j] > key) {
                queue.add(AlgoEvent.highlightLine(3));
                queue.add(AlgoEvent.compare(j, i));
                queue.add(AlgoEvent.log("a[" + j + "]=" + a[j] + " > key=" + key + " → shift right"));

                // shift value one step to right
                a[j + 1] = a[j];
                queue.add(AlgoEvent.swap(j, j + 1));  // use swap() to visualize a shift (right move)

                j--;
                state.j = j;
            }

            // Now insert key into its correct position
            queue.add(AlgoEvent.highlightLine(6));
            a[j + 1] = key;
            queue.add(AlgoEvent.log("Insert key=" + key + " at position " + (j + 1)));
            queue.add(AlgoEvent.log("Current array: " + toString(a)));

            // no more fake swap between i and j+1
        }

        queue.add(AlgoEvent.log("Insertion sort complete."));
        state.phase = "done";
        state.i = null;
        state.j = null;
    }

    private String toString(int[] arr) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(arr[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    @Override public AlgoEvent next() { return queue.next(); }
    @Override public void reset() { queue.reset(); }
    @Override public String name() { return "Insertion Sort"; }
    @Override public StepState getState() { return state; }
}
