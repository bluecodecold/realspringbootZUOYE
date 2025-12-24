package com.example.springbootzuoye.entity;

public enum AppointmentStatus {
    PENDING("待就诊"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String description;

    AppointmentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}