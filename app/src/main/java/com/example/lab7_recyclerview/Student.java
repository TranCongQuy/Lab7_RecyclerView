package com.example.lab7_recyclerview;

public class Student {
    private int id;
    private String name;
    private String email;

    public Student(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public Student(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public int getId() { return id; }

    public String getName() { return name; }
    // Bổ sung hàm setName để sửa lỗi
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    // Bổ sung hàm setEmail
    public void setEmail(String email) { this.email = email; }
}