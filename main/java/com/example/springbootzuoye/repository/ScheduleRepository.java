package com.example.springbootzuoye.repository;

import com.example.springbootzuoye.entity.Schedule;
import com.example.springbootzuoye.entity.ScheduleStatus;
import com.example.springbootzuoye.entity.ShiftType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    // 找某个医生的排班
    List<Schedule> findByDoctorId(Long doctorId);

    // 找特定状态的排班
    List<Schedule> findByStatus(ScheduleStatus status);

    // 找特定日期、特定班次、特定状态的排班 (用于自动调剂)
    List<Schedule> findByDateAndShiftTypeAndStatus(LocalDate date, ShiftType shiftType, ScheduleStatus status);
}