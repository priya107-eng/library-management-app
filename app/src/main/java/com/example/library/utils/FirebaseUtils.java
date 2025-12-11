package com.example.library.utils;

import com.example.library.admin.constants.Constants;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseUtils {
    // Returns Firestore instance
    public static FirebaseFirestore getFirestore() {
        return FirebaseFirestore.getInstance();
    }

    // Departments collection
    public static CollectionReference getDepartmentsRef() {
        return getFirestore().collection(Constants.COLLECTION_DEPARTMENTS);
    }

    public static DocumentReference getDepartmentRef(String deptCode) {
        return getDepartmentsRef().document(deptCode);
    }

    public static CollectionReference getStudentsRef(String deptCode) {
        return getDepartmentRef(deptCode).collection(Constants.COLLECTION_STUDENTS);
    }

    public static CollectionReference getBooksRef(String deptCode) {
        return getDepartmentRef(deptCode).collection(Constants.COLLECTION_BOOKS);
    }

    public static CollectionReference getReservationsRef(String deptCode) {
        return getDepartmentRef(deptCode).collection(Constants.COLLECTION_RESERVATIONS);
    }
}