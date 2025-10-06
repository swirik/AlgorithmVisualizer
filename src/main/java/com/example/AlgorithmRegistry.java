package com.example;

public final class AlgorithmRegistry {
    public enum AlgoKind { BUBBLE, HEAPIFY }

    public static AlgorithmStrategy create(AlgoKind kind) {
        return switch (kind) {
            case BUBBLE -> new BubbleSortStrategy();
            case HEAPIFY -> new HeapifyStrategy();
        };
    }

    public static String label(AlgoKind kind) {
        return switch (kind) {
            case BUBBLE -> "Bubble Sort";
            case HEAPIFY -> "Heapify (Max-Heap)";
        };
    }
}
