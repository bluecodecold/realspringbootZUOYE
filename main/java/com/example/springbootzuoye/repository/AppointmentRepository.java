package com.example.springbootzuoye.repository;

import com.example.springbootzuoye.entity.Appointment;
import com.example.springbootzuoye.entity.AppointmentStatus; // ✅ 必须导入这个独立枚举
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // 1. 根据患者ID查询
    List<Appointment> findByPatientId(Long patientId);

    // 2. 根据医生ID查询
    List<Appointment> findByDoctorId(Long doctorId);

    // 3. 这里的参数必须是 AppointmentStatus，不能是 Appointment.AppointmentStatus
    List<Appointment> findByStatus(AppointmentStatus status);

    // 3. 如果你有自定义的更新方法，也请检查
    @Transactional
    @Modifying
    @Query("UPDATE Appointment a SET a.status = ?2 WHERE a.id = ?1")
    void updateStatus(Long id, AppointmentStatus status);
}