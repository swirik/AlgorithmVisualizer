package com.example;

public enum Language {
    JAVA("Java"),
    CPP("C++"),
    PYTHON("Python");

    private final String label;
    Language(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
