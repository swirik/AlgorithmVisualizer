package com.example;

public interface AlgorithmStrategy {
    /** Called once to (re)build events based on the array snapshot. */
    void plan(int[] arraySnapshot);

    /** Next event to execute (or null if finished). */
    AlgoEvent next();

    /** Reset internal cursor to the beginning. */
    void reset();

    /** Human name for UI. */
    String name();

    /** Expose live step variables for the inspector (may be null). */
    StepState getState();

    /** Holder for common variables */
    class StepState {
        public Integer i;
        public Integer j;
        public Integer n;
        public Integer k;     // optional (heap index, etc.)
        public String phase;  // e.g., "build-heap", "sift-down"
    }
}
