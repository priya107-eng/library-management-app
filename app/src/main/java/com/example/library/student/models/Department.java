package com.example.library.student.models;

/**
 * Model representing a department (or shelf/category).
 * Suitable for Firestore, adapters, and display.
 */
public class Department {
    private String name;

    // Required no-argument constructor for Firestore and adapters
    public Department() { }

    public Department(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
}