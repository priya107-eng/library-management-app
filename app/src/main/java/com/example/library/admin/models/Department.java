package com.example.library.admin.models;

public class Department {
    private String name;
    private String code;
    private String emoji;

    // Default constructor required for Firebase/Firestore
    public Department() {}

    public Department(String name, String code, String emoji) {
        this.name = name;
        this.code = code;
        this.emoji = emoji;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }
}