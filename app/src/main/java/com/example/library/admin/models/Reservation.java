package com.example.library.admin.models;

import java.io.Serializable;

/**
 * Model representing a student's reservation for admin-side.
 * Firestore-compatible (no-argument constructor, matching field names).
 * Serializable for adapter/intent support.
 * Enhanced with field compatibility for both old and new Firestore document formats.
 */
public class Reservation implements Serializable {

    private String reservationId;
    private String bookId;
    private String bookTitle;           // Must match Firestore field name exactly
    private String author;              // Book author (ADDED - this was missing!)
    private String studentUid;
    private String studentName;
    private String studentDepartment;   // Correct field name for admin queries
    private String requestedDate;
    private String status;
    private long timestamp;

    // Additional fields for enhanced compatibility
    private String startDate;           // Booking start date
    private String dueDate;             // Booking due date
    private String lastUpdated;         // When was this reservation last modified

    // Required public no-argument constructor for Firestore
    public Reservation() {
        this.timestamp = System.currentTimeMillis();
    }

    // Full constructor
    public Reservation(String reservationId, String bookId, String bookTitle, String author,
                       String studentUid, String studentName, String studentDepartment,
                       String requestedDate, String status, long timestamp) {
        this.reservationId = reservationId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.author = author;
        this.studentUid = studentUid;
        this.studentName = studentName;
        this.studentDepartment = studentDepartment;
        this.requestedDate = requestedDate;
        this.status = status;
        this.timestamp = timestamp;
    }

    // Enhanced constructor with all fields
    public Reservation(String reservationId, String bookId, String bookTitle, String author,
                       String studentUid, String studentName, String studentDepartment,
                       String requestedDate, String startDate, String dueDate, String status,
                       long timestamp) {
        this(reservationId, bookId, bookTitle, author, studentUid, studentName,
                studentDepartment, requestedDate, status, timestamp);
        this.startDate = startDate;
        this.dueDate = dueDate;
    }

    // Getters with null safety
    public String getReservationId() { return reservationId != null ? reservationId : ""; }
    public String getBookId() { return bookId != null ? bookId : ""; }
    public String getBookTitle() { return bookTitle != null ? bookTitle : "Unknown Book"; }
    public String getAuthor() { return author != null ? author : "Unknown Author"; }
    public String getStudentUid() { return studentUid != null ? studentUid : ""; }
    public String getStudentName() { return studentName != null ? studentName : "Unknown Student"; }
    public String getStudentDepartment() { return studentDepartment != null ? studentDepartment : ""; }
    public String getRequestedDate() { return requestedDate != null ? requestedDate : ""; }
    public String getStatus() { return status != null ? status : "Unknown"; }
    public String getStartDate() { return startDate != null ? startDate : ""; }
    public String getDueDate() { return dueDate != null ? dueDate : ""; }
    public String getLastUpdated() { return lastUpdated != null ? lastUpdated : ""; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setReservationId(String reservationId) { this.reservationId = reservationId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public void setAuthor(String author) { this.author = author; }  // ✅ ADDED - this fixes your error!
    public void setStudentUid(String studentUid) { this.studentUid = studentUid; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setStudentDepartment(String studentDepartment) { this.studentDepartment = studentDepartment; }
    public void setRequestedDate(String requestedDate) { this.requestedDate = requestedDate; }
    public void setStatus(String status) { this.status = status; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    // Utility methods for status checking
    public boolean isPending() {
        return "Pending".equalsIgnoreCase(getStatus()) || "pending".equalsIgnoreCase(getStatus());
    }

    public boolean isApproved() {
        return "Approved".equalsIgnoreCase(getStatus()) || "approved".equalsIgnoreCase(getStatus());
    }

    public boolean isRejected() {
        return "Rejected".equalsIgnoreCase(getStatus()) || "rejected".equalsIgnoreCase(getStatus());
    }

    public boolean isCancelled() {
        return "Cancelled".equalsIgnoreCase(getStatus()) || "cancelled".equalsIgnoreCase(getStatus());
    }

    // Display methods for UI
    public String getDisplayStatus() {
        String displayStatus = getStatus();
        if (displayStatus.isEmpty()) return "Unknown";
        // Capitalize first letter for display
        return displayStatus.substring(0, 1).toUpperCase() + displayStatus.substring(1).toLowerCase();
    }

    public String getDisplayBookInfo() {
        return getBookTitle() + " by " + getAuthor();
    }

    public String getDisplayStudentInfo() {
        return getStudentName() + " (" + getStudentDepartment() + ")";
    }

    // Enhanced toString for debugging
    @Override
    public String toString() {
        return "Reservation{" +
                "reservationId='" + reservationId + '\'' +
                ", bookId='" + bookId + '\'' +
                ", bookTitle='" + bookTitle + '\'' +
                ", author='" + author + '\'' +
                ", studentUid='" + studentUid + '\'' +
                ", studentName='" + studentName + '\'' +
                ", studentDepartment='" + studentDepartment + '\'' +
                ", requestedDate='" + requestedDate + '\'' +
                ", status='" + status + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }

    // Compatibility for document-based APIs
    public String getDocumentId() { return getReservationId(); }
    public void setDocumentId(String id) { setReservationId(id); }
}