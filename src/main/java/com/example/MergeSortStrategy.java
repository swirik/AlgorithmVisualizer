package com.example;

import java.util.Arrays;

public class MergeSortStrategy implements AlgorithmStrategy {

    private final EventQueue q = new EventQueue();
    private final StepState state = new StepState();

    @Override
    public void plan(int[] arr) {
        q.clear();
        state.n = arr.length;
        state.phase = "merge-sort";

        // two snapshots: one frozen for "divide" labels, one for actual merging
        int[] orig = arr.clone();   // never mutated (for initial node text)
        int[] work = arr.clone();   // mutated during merges

        emitDivide(orig, work, 0, arr.length - 1, 0, 0);

        q.add(AlgoEvent.log("Merge sort complete."));
        state.phase = "done";
        state.i = state.j = null;
    }

    // Build recursion tree (preorder) and enqueue merge writes
    private void emitDivide(int[] orig, int[] work, int l, int r, int depth, int slot) {
        if (l > r) return;

        // INITIAL label must come from the frozen snapshot
        q.add(AlgoEvent.mergeCreateNode(l, r, depth, slot));
        q.add(AlgoEvent.mergeSetText(depth, slot, slice(orig, l, r)));

        if (l == r) return;

        int m = (l + r) / 2;

        // recurse
        emitDivide(orig, work, l,     m, depth + 1, slot * 2);
        emitDivide(orig, work, m + 1, r, depth + 1, slot * 2 + 1);

        // merge step (mutates work), and update node label AFTER the merge from 'work'
        q.add(AlgoEvent.mergeHighlightNode(depth, slot));
        q.add(AlgoEvent.log("Merge [" + l + ".." + m + "] + [" + (m + 1) + ".." + r + "]"));
        mergeAndEmit(work, l, m, r);
        q.add(AlgoEvent.mergeSetText(depth, slot, slice(work, l, r)));
    }

    private void mergeAndEmit(int[] a, int l, int m, int r) {
        int n1 = m - l + 1, n2 = r - m;
        int[] L = new int[n1], R = new int[n2];
        for (int i = 0; i < n1; i++) L[i] = a[l + i];
        for (int j = 0; j < n2; j++) R[j] = a[m + 1 + j];

        int i = 0, j = 0, k = l;
        while (i < n1 && j < n2) {
            q.add(AlgoEvent.log("Compare L[" + i + "]=" + L[i] + " vs R[" + j + "]=" + R[j]));
            if (L[i] <= R[j]) {
                a[k] = L[i];
                q.add(AlgoEvent.write(k, a[k]));  // make the array view reflect the write
                i++; k++;
            } else {
                a[k] = R[j];
                q.add(AlgoEvent.write(k, a[k]));
                j++; k++;
            }
        }
        while (i < n1) { a[k] = L[i]; q.add(AlgoEvent.write(k, a[k])); i++; k++; }
        while (j < n2) { a[k] = R[j]; q.add(AlgoEvent.write(k, a[k])); j++; k++; }
    }

    private static String slice(int[] a, int l, int r) {
        if (l > r) return "[]";
        return Arrays.toString(Arrays.copyOfRange(a, l, r + 1));
    }

    @Override public AlgoEvent next() { return q.next(); }
    @Override public void reset() { q.reset(); }
    @Override public String name() { return "Merge Sort"; }
    @Override public StepState getState() { return state; }
}
