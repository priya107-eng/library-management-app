package com.example.library.student.models;

import java.io.Serializable;

/**
 * Represents a reservation/booking made by a student for a book.
 * Serializable for intent passing and fully Firestore-compatible.
 */
public class Reservation implements Serializable {

    // Firestore document ID for this reservation (optional but useful)
    private String reservationId;

    // Book and student info
    private String bookId;              // Book Firestore ID
    private String bookTitle;           // Title of the reserved book
    private String studentUid;          // UID of the reserving student
    private String studentName;         // Student's name for Admin display
    private String studentDepartment;   // Student's department for filtering

    // Reservation details
    private String requestedDate;       // Booking/request date (String, e.g., "28 Aug 2025")
    private String status;              // "Pending", "Approved", "Rejected", etc.
    private long timestamp;             // Booking time in millis since epoch

    // Required public no-arg constructor for Firestore/serialization
    public Reservation() {}

    // Full constructor
    public Reservation(String reservationId, String bookId, String bookTitle, String studentUid,
                       String studentName, String studentDepartment, String requestedDate,
                       String status, long timestamp) {
        this.reservationId = reservationId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.studentUid = studentUid;
        this.studentName = studentName;
        this.studentDepartment = studentDepartment;
        this.requestedDate = requestedDate;
        this.status = status;
        this.timestamp = timestamp;
    }

    // Getters
    public String getReservationId() { return reservationId; }
    public String getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public String getStudentUid() { return studentUid; }
    public String getStudentName() { return studentName; }
    public String getStudentDepartment() { return studentDepartment; }
    public String getRequestedDate() { return requestedDate; }
    public String getStatus() { return status; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setReservationId(String reservationId) { this.reservationId = reservationId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public void setStudentUid(String studentUid) { this.studentUid = studentUid; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setStudentDepartment(String studentDepartment) { this.studentDepartment = studentDepartment; }
    public void setRequestedDate(String requestedDate) { this.requestedDate = requestedDate; }
    public void setStatus(String status) { this.status = status; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    // For adapter/activity/document compatibility
    public String getDocumentId() { return reservationId; }
    public void setDocumentId(String id) { this.reservationId = id; }
}