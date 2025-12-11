package com.example.library.student.models;

/**
 * Represents a department shelf in the library, holding a count of books.
 */
public class Shelf {
    private String departmentName;
    private int bookCount;

    // Required no-arg constructor for Firestore/serialization
    public Shelf() {}

    public Shelf(String departmentName, int bookCount) {
        this.departmentName = departmentName;
        this.bookCount = bookCount;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public int getBookCount() {
        return bookCount;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public void setBookCount(int bookCount) {
        this.bookCount = bookCount;
    }

    /**
     * Provided for compatibility—some adapters/code expect shelves to have a 'name'.
     */
    public String getName() {
        return departmentName;
    }
}