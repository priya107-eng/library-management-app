package com.example.library.student.models;

import java.io.Serializable;

/**
 * Represents a student user and their profile information.
 * Firestore/Serializable compatible for Android.
 */
public class Student implements Serializable {
    private String name;
    private String email;
    private String department;
    private String rollNumber;
    private String role; // e.g., "student", "admin", etc.

    // Required no-arg constructor for Firestore/serialization
    public Student() {}

    public Student(String name, String email, String department, String rollNumber, String role) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.rollNumber = rollNumber;
        this.role = role;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getRollNumber() { return rollNumber; }
    public String getRole() { return role; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setDepartment(String department) { this.department = department; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setRole(String role) { this.role = role; }
}