package com.example.library.admin.models;

public class Student {
    private String name;
    private String rollNumber;
    private String email;
    private String department;
    private String imageUrl;
    private String documentId; // Firestore doc ID for adapter and deletion

    // Fields for issued and booked counts
    private int booksIssuedCount;
    private int booksBookedCount;

    public Student() {
        // Required for Firestore deserialization
        this.booksIssuedCount = 0;
        this.booksBookedCount = 0;
    }

    public Student(String name, String rollNumber, String email, String department, String imageUrl) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.email = email;
        this.department = department;
        this.imageUrl = imageUrl;
        this.booksIssuedCount = 0;
        this.booksBookedCount = 0;
    }

    public Student(String name, String rollNumber, String email, String department,
                   String imageUrl, int booksIssuedCount, int booksBookedCount) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.email = email;
        this.department = department;
        this.imageUrl = imageUrl;
        this.booksIssuedCount = booksIssuedCount;
        this.booksBookedCount = booksBookedCount;
    }

    // Getters
    public String getName() { return name; }
    public String getRollNumber() { return rollNumber; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getImageUrl() { return imageUrl; }
    public int getBooksIssuedCount() { return booksIssuedCount; }
    public int getBooksBookedCount() { return booksBookedCount; }
    public String getDocumentId() { return documentId; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setEmail(String email) { this.email = email; }
    public void setDepartment(String department) { this.department = department; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setBooksIssuedCount(int booksIssuedCount) { this.booksIssuedCount = booksIssuedCount; }
    public void setBooksBookedCount(int booksBookedCount) { this.booksBookedCount = booksBookedCount; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
}