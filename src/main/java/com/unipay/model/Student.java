package com.unipay.model;

public class Student {
    private int id;
    private int userId;
    private String studentId;
    private String department;
    private String level;
    private String fatherName;
    private String guardianPhone;

    public Student() {
    }

    public Student(int userId, String studentId, String department, String level) {
        this.userId = userId;
        this.studentId = studentId;
        this.department = department;
        this.level = level;
    }

    public Student(int userId, String studentId, String department, String level, String fatherName, String guardianPhone) {
        this.userId = userId;
        this.studentId = studentId;
        this.department = department;
        this.level = level;
        this.fatherName = fatherName;
        this.guardianPhone = guardianPhone;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public String getGuardianPhone() {
        return guardianPhone;
    }

    public void setGuardianPhone(String guardianPhone) {
        this.guardianPhone = guardianPhone;
    }
}
