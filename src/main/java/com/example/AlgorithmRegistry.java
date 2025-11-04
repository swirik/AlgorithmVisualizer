package com.example;

public final class AlgorithmRegistry {
    public enum AlgoKind { BUBBLE, HEAPIFY, INSERTION, MERGE }

    public static AlgorithmStrategy create(AlgoKind kind) {
        return switch (kind) {
            case BUBBLE -> new BubbleSortStrategy();
            case HEAPIFY -> new HeapifyStrategy();
            case INSERTION -> new InsertionSortStrategy(); // ✅ add this
            case MERGE -> new MergeSortStrategy();
        };
    }

    public static String label(AlgoKind kind) {
        return switch (kind) {
            case BUBBLE -> "Bubble Sort";
            case HEAPIFY -> "Heapify (Max-Heap)";
            case INSERTION -> "Insertion Sort"; // ✅ add this
            case MERGE -> "Merge Sort";
        };
    }

}
