package com.example.springbootzuoye.entity;

import jakarta.persistence.*; // Spring Boot 3+
// import javax.persistence.*; // Spring Boot 2
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private User patient;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private User doctor;

    // 注意：数据库中appointments表没有schedule_id列，所以移除了schedule关联
    // 如果将来需要关联排班，请先在数据库中添加schedule_id列，然后取消下面的注释
    // @ManyToOne
    // @JoinColumn(name = "schedule_id", nullable = true)
    // private Schedule schedule;

    private LocalDateTime appointmentTime;

    private LocalDateTime createTime;

    private String symptoms;

    private String diagnosis;

    private String prescription;

    // ⚠️ 关键点：这里直接引用同包下的独立文件，千万不要在这里面再写 enum 定义！
    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    // --- Getters and Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getPatient() { return patient; }
    public void setPatient(User patient) { this.patient = patient; }
    public User getDoctor() { return doctor; }
    public void setDoctor(User doctor) { this.doctor = doctor; }
    // public Schedule getSchedule() { return schedule; }
    // public void setSchedule(Schedule schedule) { this.schedule = schedule; }
    public LocalDateTime getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(LocalDateTime appointmentTime) { this.appointmentTime = appointmentTime; }
    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }
    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }
    public String getPrescription() { return prescription; }
    public void setPrescription(String prescription) { this.prescription = prescription; }
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
// ⛔️ 检查这里！确保文件底部没有 public enum AppointmentStatus { ... }