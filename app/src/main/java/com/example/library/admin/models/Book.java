package com.example.library.admin.models;

import com.google.firebase.Timestamp;

/**
 * Represents a book in the admin-side library management,
 * and also an entry in a student's issuedBooks subcollection.
 */
public class Book {
    private String title = "";
    private String author = "";
    private String department = "";
    private String bookId = "";
    private String imageUrl = "";
    private String documentId = "";
    private int bookingCount = 0;
    private int wishlistCount = 0;
    private boolean available = true;
    private int count = 0;

    // Fields for issued book context
    private Timestamp issueDate; // Firestore Timestamp
    private Timestamp dueDate;   // Firestore Timestamp

    // No-argument constructor (REQUIRED for Firestore)
    public Book() { }

    // Basic constructor
    public Book(String title, String author, String department, String bookId, String imageUrl, int count) {
        this.title = title;
        this.author = author;
        this.department = department;
        this.bookId = bookId;
        this.imageUrl = imageUrl;
        this.count = count;
    }

    // Full constructor
    public Book(String title, String author, String department, String bookId, String imageUrl,
                int bookingCount, int wishlistCount, boolean available, int count,
                Timestamp issueDate, Timestamp dueDate) {
        this.title = title;
        this.author = author;
        this.department = department;
        this.bookId = bookId;
        this.imageUrl = imageUrl;
        this.bookingCount = bookingCount;
        this.wishlistCount = wishlistCount;
        this.available = available;
        this.count = count;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
    }

    // Getters
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getDepartment() { return department; }
    public String getBookId() { return bookId; }
    public String getImageUrl() { return imageUrl; }
    public String getDocumentId() { return documentId; }
    public int getBookingCount() { return bookingCount; }
    public int getWishlistCount() { return wishlistCount; }
    public boolean isAvailable() { return available; }
    public int getCount() { return count; }
    public Timestamp getIssueDate() { return issueDate; }
    public Timestamp getDueDate() { return dueDate; }

    // Setters
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setDepartment(String department) { this.department = department; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
    public void setBookingCount(int bookingCount) { this.bookingCount = bookingCount; }
    public void setWishlistCount(int wishlistCount) { this.wishlistCount = wishlistCount; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setCount(int count) { this.count = count; }
    public void setIssueDate(Timestamp issueDate) { this.issueDate = issueDate; }
    public void setDueDate(Timestamp dueDate) { this.dueDate = dueDate; }
}