package com.example.library.admin.constants;

public class Constants {

    // Intent Keys
    public static final String EXTRA_DEPARTMENT_NAME = "EXTRA_DEPARTMENT_NAME";
    public static final String EXTRA_STUDENT_ID = "EXTRA_STUDENT_ID";
    public static final String EXTRA_BOOK_ID = "EXTRA_BOOK_ID";
    public static final String EXTRA_STUDENT_NAME = "EXTRA_STUDENT_NAME";
    public static final String EXTRA_STUDENT_ROLL = "EXTRA_STUDENT_ROLL";
    public static final String EXTRA_STUDENT_EMAIL = "EXTRA_STUDENT_EMAIL";
    public static final String EXTRA_STUDENT_IMAGE_URL = "EXTRA_STUDENT_IMAGE_URL";
    public static final String EXTRA_DEPARTMENT_CODE = "EXTRA_DEPARTMENT_CODE";
    public static final String EXTRA_DOCUMENT_ID = "EXTRA_DOCUMENT_ID";

    // Department Codes/Names
    public static final String DEPT_CSE   = "CSE";
    public static final String DEPT_IT    = "IT";
    public static final String DEPT_AIDS  = "AIDS";
    public static final String DEPT_EEE   = "EEE";
    public static final String DEPT_ECE   = "ECE";
    public static final String DEPT_MECH  = "MECH";
    public static final String DEPT_CIVIL = "CIVIL";

    // Firebase/Database Collection Names
    public static final String COLLECTION_DEPARTMENTS = "departments";
    public static final String COLLECTION_BOOKS       = "books";
    public static final String COLLECTION_STUDENTS    = "students";
    public static final String COLLECTION_RESERVATIONS = "reservations";

    // Common Font (if using in code)
    public static final String DEFAULT_FONT = "sans-serif-medium";

    // Activity Request Codes
    public static final int REQUEST_ADD_STUDENT = 1001;
    public static final int REQUEST_EDIT_BOOK   = 2001;

    // Department Emojis (for quick access if you want)
    public static final String EMOJI_CSE   = "💻";
    public static final String EMOJI_IT    = "🖥";
    public static final String EMOJI_AIDS  = "🤖";
    public static final String EMOJI_EEE   = "🔌";
    public static final String EMOJI_ECE   = "📡";
    public static final String EMOJI_MECH  = "⚙";
    public static final String EMOJI_CIVIL = "🏗";
}