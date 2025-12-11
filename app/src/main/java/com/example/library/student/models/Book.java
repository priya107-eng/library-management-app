package com.example.library.student.models;

import java.io.Serializable;

/**
 * Represents a book in the student's view of the library.
 * This class is serializable for passing between activities/fragments.
 * Compatible with Firestore data mapping and admin-student integration.
 */
public class Book implements Serializable {
    private String title;
    private String author;
    private String department;
    private String documentId;    // Firestore doc ID (unique identifier)
    private String imageUrl;      // Cover image URL (from Firestore/Storage)
    private String bookCoverUrl;  // Alternative field name for cover URL
    private int bookingCount;     // Current booking count (active bookings)
    private int wishlistCount;    // Number of wishlists this book is on
    private boolean available;    // Is the book available for reservation?
    private int count;            // Number of available copies in stock
    private boolean wishlisted;   // Is this book wishlisted BY THIS USER?

    // Additional fields for admin compatibility
    private String isbn;          // ISBN number
    private String publisher;     // Book publisher
    private String publicationYear; // Year of publication
    private String description;   // Book description
    private String category;      // Book category/genre
    private long timestamp;       // Creation/modification timestamp

    // Required no-argument constructor for Firestore/serialization
    public Book() {
        // Set defaults to prevent accidental nulls/inits
        this.title = "";
        this.author = "";
        this.department = "";
        this.documentId = "";
        this.imageUrl = "";
        this.bookCoverUrl = "";
        this.bookingCount = 0;
        this.wishlistCount = 0;
        this.available = false;
        this.count = 0;
        this.wishlisted = false;
        this.isbn = "";
        this.publisher = "";
        this.publicationYear = "";
        this.description = "";
        this.category = "";
        this.timestamp = System.currentTimeMillis();
    }

    // Basic constructor (for partial use)
    public Book(String title, String author, String department, String documentId, String imageUrl) {
        this();
        this.title = title;
        this.author = author;
        this.department = department;
        this.documentId = documentId;
        this.imageUrl = imageUrl;
        this.bookCoverUrl = imageUrl; // Set both for compatibility
    }

    // Enhanced constructor (common fields)
    public Book(String title, String author, String department, String documentId, String imageUrl,
                int count, boolean available) {
        this(title, author, department, documentId, imageUrl);
        this.count = count;
        this.available = available;
    }

    // Full constructor (all fields)
    public Book(String title, String author, String department, String documentId, String imageUrl,
                int bookingCount, int wishlistCount, boolean available, int count, boolean wishlisted) {
        this.title = title;
        this.author = author;
        this.department = department;
        this.documentId = documentId;
        this.imageUrl = imageUrl;
        this.bookCoverUrl = imageUrl;
        this.bookingCount = bookingCount;
        this.wishlistCount = wishlistCount;
        this.available = available;
        this.count = count;
        this.wishlisted = wishlisted;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters
    public String getTitle() { return title != null ? title : ""; }
    public String getAuthor() { return author != null ? author : ""; }
    public String getDepartment() { return department != null ? department : ""; }
    public String getDocumentId() { return documentId != null ? documentId : ""; }
    public String getImageUrl() {
        if (imageUrl != null && !imageUrl.isEmpty()) return imageUrl;
        if (bookCoverUrl != null && !bookCoverUrl.isEmpty()) return bookCoverUrl;
        return "";
    }
    public String getBookCoverUrl() { return getImageUrl(); } // Alias for compatibility
    public int getBookingCount() { return bookingCount; }
    public int getWishlistCount() { return wishlistCount; }
    public boolean isAvailable() { return available && count > 0; } // Available if count > 0
    public int getCount() { return count; }
    public boolean isWishlisted() { return wishlisted; }
    public String getIsbn() { return isbn != null ? isbn : ""; }
    public String getPublisher() { return publisher != null ? publisher : ""; }
    public String getPublicationYear() { return publicationYear != null ? publicationYear : ""; }
    public String getDescription() { return description != null ? description : ""; }
    public String getCategory() { return category != null ? category : ""; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setDepartment(String department) { this.department = department; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        this.bookCoverUrl = imageUrl; // Keep both synchronized
    }
    public void setBookCoverUrl(String bookCoverUrl) {
        this.bookCoverUrl = bookCoverUrl;
        this.imageUrl = bookCoverUrl; // Keep both synchronized
    }
    public void setBookingCount(int bookingCount) { this.bookingCount = bookingCount; }
    public void setWishlistCount(int wishlistCount) { this.wishlistCount = wishlistCount; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setCount(int count) {
        this.count = count;
        this.available = count > 0; // Auto-update availability
    }
    public void setWishlisted(boolean wishlisted) { this.wishlisted = wishlisted; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public void setPublicationYear(String publicationYear) { this.publicationYear = publicationYear; }
    public void setDescription(String description) { this.description = description; }
    public void setCategory(String category) { this.category = category; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    // Utility methods
    public boolean hasImage() {
        return getImageUrl() != null && !getImageUrl().trim().isEmpty();
    }

    public boolean isBookable() {
        return isAvailable() && getCount() > 0;
    }

    public String getDisplayTitle() {
        String displayTitle = getTitle();
        return displayTitle.isEmpty() ? "Untitled Book" : displayTitle;
    }

    public String getDisplayAuthor() {
        String displayAuthor = getAuthor();
        return displayAuthor.isEmpty() ? "Unknown Author" : displayAuthor;
    }

    // For debugging/logging
    @Override
    public String toString() {
        return "Book{" +
                "title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", department='" + department + '\'' +
                ", count=" + count +
                ", available=" + available +
                ", wishlisted=" + wishlisted +
                '}';
    }
}