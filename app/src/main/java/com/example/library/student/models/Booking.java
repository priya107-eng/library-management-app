package com.example.library.student.models;

import java.io.Serializable;

/**
 * Model representing a student's book booking/reservation.
 * Serializable for inter-activity/fragment passing in Android.
 * Compatible with Firestore data mapping and admin dashboard integration.
 */
public class Booking implements Serializable {
    // Firestore document ID for this booking/reservation
    private String bookingId;

    // Book information - supporting both field name variations
    private String bookId;              // Book's unique Firestore ID
    private String title;               // Book title (legacy field)
    private String bookTitle;           // Book title (correct field for admin)
    private String author;              // Book author
    private String department;          // Department (legacy field)
    private String studentDepartment;   // Student department (correct field for admin)
    private String bookCoverUrl;        // URL for the book cover image

    // Student (borrower) information
    private String studentUid;          // UID of the student who booked
    private String studentName;         // Student name (correct field)
    private String borrowerName;        // Student name (alias)
    private String borrowerRoll;        // Roll number
    private String borrowerEmail;       // Email address

    // Booking/reservation status and dates
    private String status;              // "Pending", "Approved", "Rejected", etc.
    private String requestedDate;       // Date when request was made
    private String startDate;           // Booking start date
    private String dueDate;             // Booking due/return date
    private long timestamp;             // Timestamp for sorting/tracking

    // Required no-argument constructor (for Firestore/serialization)
    public Booking() {
        this.timestamp = System.currentTimeMillis();
    }

    // Enhanced constructor with correct field names
    public Booking(String bookingId, String bookId, String bookTitle, String author,
                   String studentDepartment, String status, String studentUid, String studentName,
                   String bookCoverUrl, String borrowerRoll, String borrowerEmail,
                   String requestedDate, String startDate, String dueDate) {
        this.bookingId = bookingId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.title = bookTitle; // Keep synchronized
        this.author = author;
        this.studentDepartment = studentDepartment;
        this.department = studentDepartment; // Keep synchronized
        this.status = status;
        this.studentUid = studentUid;
        this.studentName = studentName;
        this.borrowerName = studentName; // Keep synchronized
        this.bookCoverUrl = bookCoverUrl;
        this.borrowerRoll = borrowerRoll;
        this.borrowerEmail = borrowerEmail;
        this.requestedDate = requestedDate;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.timestamp = System.currentTimeMillis();
    }

    // Legacy constructor for backward compatibility
    public Booking(String bookingId, String bookId, String department,
                   String title, String author, String status, String studentUid,
                   String bookCoverUrl, String borrowerName, String borrowerRoll,
                   String borrowerEmail, String startDate, String dueDate) {
        this(bookingId, bookId, title, author, department, status, studentUid, borrowerName,
                bookCoverUrl, borrowerRoll, borrowerEmail, null, startDate, dueDate);
    }

    // Smart getters that handle both field variations
    public String getBookingId() { return bookingId != null ? bookingId : ""; }
    public String getBookId() { return bookId != null ? bookId : ""; }

    // Department getter - prefers studentDepartment, falls back to department
    public String getDepartment() {
        if (studentDepartment != null && !studentDepartment.isEmpty()) return studentDepartment;
        if (department != null && !department.isEmpty()) return department;
        return "";
    }
    public String getStudentDepartment() { return getDepartment(); }

    // Title getter - prefers bookTitle, falls back to title
    public String getTitle() {
        if (bookTitle != null && !bookTitle.isEmpty()) return bookTitle;
        if (title != null && !title.isEmpty()) return title;
        return "";
    }
    public String getBookTitle() { return getTitle(); }

    // Name getter - prefers studentName, falls back to borrowerName
    public String getBorrowerName() {
        if (studentName != null && !studentName.isEmpty()) return studentName;
        if (borrowerName != null && !borrowerName.isEmpty()) return borrowerName;
        return "";
    }
    public String getStudentName() { return getBorrowerName(); }

    public String getAuthor() { return author != null ? author : ""; }
    public String getStatus() { return status != null ? status : ""; }
    public String getStudentUid() { return studentUid != null ? studentUid : ""; }
    public String getBookCoverUrl() { return bookCoverUrl != null ? bookCoverUrl : ""; }
    public String getBorrowerRoll() { return borrowerRoll != null ? borrowerRoll : ""; }
    public String getBorrowerEmail() { return borrowerEmail != null ? borrowerEmail : ""; }
    public String getRequestedDate() { return requestedDate != null ? requestedDate : ""; }
    public String getStartDate() { return startDate != null ? startDate : ""; }
    public String getDueDate() { return dueDate != null ? dueDate : ""; }
    public long getTimestamp() { return timestamp; }

    // Setters that keep fields synchronized
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public void setBookId(String bookId) { this.bookId = bookId; }

    public void setDepartment(String department) {
        this.department = department;
        this.studentDepartment = department; // Keep synchronized
    }
    public void setStudentDepartment(String studentDepartment) {
        this.studentDepartment = studentDepartment;
        this.department = studentDepartment; // Keep synchronized
    }

    public void setTitle(String title) {
        this.title = title;
        this.bookTitle = title; // Keep synchronized
    }
    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
        this.title = bookTitle; // Keep synchronized
    }

    public void setBorrowerName(String borrowerName) {
        this.borrowerName = borrowerName;
        this.studentName = borrowerName; // Keep synchronized
    }
    public void setStudentName(String studentName) {
        this.studentName = studentName;
        this.borrowerName = studentName; // Keep synchronized
    }

    public void setAuthor(String author) { this.author = author; }
    public void setStatus(String status) { this.status = status; }
    public void setStudentUid(String studentUid) { this.studentUid = studentUid; }
    public void setBookCoverUrl(String bookCoverUrl) { this.bookCoverUrl = bookCoverUrl; }
    public void setBorrowerRoll(String borrowerRoll) { this.borrowerRoll = borrowerRoll; }
    public void setBorrowerEmail(String borrowerEmail) { this.borrowerEmail = borrowerEmail; }
    public void setRequestedDate(String requestedDate) { this.requestedDate = requestedDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    /** Firestore compatibility: use documentId for adapters or queries */
    public String getDocumentId() { return getBookingId(); }
    public void setDocumentId(String id) { setBookingId(id); }

    // Utility methods
    public boolean isPending() {
        return "Pending".equalsIgnoreCase(getStatus()) || "pending".equalsIgnoreCase(getStatus());
    }

    public boolean isApproved() {
        return "Approved".equalsIgnoreCase(getStatus()) || "approved".equalsIgnoreCase(getStatus());
    }

    public boolean isRejected() {
        return "Rejected".equalsIgnoreCase(getStatus()) || "rejected".equalsIgnoreCase(getStatus());
    }

    public String getDisplayTitle() {
        String displayTitle = getTitle();
        return displayTitle.isEmpty() ? "Unknown Book" : displayTitle;
    }

    public String getDisplayStatus() {
        String displayStatus = getStatus();
        if (displayStatus.isEmpty()) return "Unknown";
        // Capitalize first letter for display
        return displayStatus.substring(0, 1).toUpperCase() + displayStatus.substring(1).toLowerCase();
    }

    // For debugging/logging
    @Override
    public String toString() {
        return "Booking{" +
                "bookingId='" + bookingId + '\'' +
                ", bookTitle='" + getTitle() + '\'' +
                ", studentDepartment='" + getDepartment() + '\'' +
                ", studentName='" + getBorrowerName() + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}