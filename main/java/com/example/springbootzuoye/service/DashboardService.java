package com.example.springbootzuoye.service;

import com.example.springbootzuoye.entity.Appointment;
import com.example.springbootzuoye.entity.AppointmentStatus;
import com.example.springbootzuoye.entity.MedicalRecord;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.entity.Schedule;
import com.example.springbootzuoye.repository.AppointmentRepository;
import com.example.springbootzuoye.repository.RoomRepository;
import com.example.springbootzuoye.repository.MedicalRecordRepository;
import com.example.springbootzuoye.repository.ScheduleRepository;
import com.example.springbootzuoye.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    /**
     * 获取管理员仪表板的统计数据
     */
    public Map<String, Object> getAdminDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // 1. 用户统计
        long totalUsers = userRepository.count();
        List<User> patients = userRepository.findByRole(User.UserRole.PATIENT);
        List<User> doctors = userRepository.findByRole(User.UserRole.DOCTOR);
        List<User> admins = userRepository.findByRole(User.UserRole.ADMIN);
        
        long patientCount = patients.size();
        long doctorCount = doctors.size();
        long adminCount = admins.size();

        stats.put("totalUsers", totalUsers);
        stats.put("patientCount", patientCount);
        stats.put("doctorCount", doctorCount);
        stats.put("adminCount", adminCount);

        // 2. 今日预约统计
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        List<Appointment> allAppointments = appointmentRepository.findAll();
        List<Appointment> todayAppointments = allAppointments.stream()
                .filter(apt -> {
                    if (apt.getAppointmentTime() == null) return false;
                    LocalDateTime aptTime = apt.getAppointmentTime();
                    return !aptTime.isBefore(startOfDay) && !aptTime.isAfter(endOfDay);
                })
                .collect(Collectors.toList());

        long todayAppointmentCount = todayAppointments.size();
        long pendingCount = todayAppointments.stream()
                .filter(apt -> apt.getStatus() == AppointmentStatus.PENDING)
                .count();
        long completedCount = todayAppointments.stream()
                .filter(apt -> apt.getStatus() == AppointmentStatus.COMPLETED)
                .count();

        stats.put("todayAppointmentCount", todayAppointmentCount);
        stats.put("pendingAppointmentCount", pendingCount);
        stats.put("completedAppointmentCount", completedCount);

        // 3. 病房统计
        long totalBeds = roomRepository.findAll().stream()
                .mapToInt(room -> room.getCapacity() != null ? room.getCapacity() : 0)
                .sum();
        long occupiedBeds = roomRepository.findAll().stream()
                .mapToInt(room -> room.getOccupied() != null ? room.getOccupied() : 0)
                .sum();
        double roomUsageRate = totalBeds > 0 ? (occupiedBeds * 100.0 / totalBeds) : 0;

        stats.put("totalBeds", totalBeds);
        stats.put("occupiedBeds", occupiedBeds);
        stats.put("roomUsageRate", Math.round(roomUsageRate * 10.0) / 10.0);

        // 4. 病历统计
        List<MedicalRecord> allRecords = medicalRecordRepository.findAll();
        List<MedicalRecord> todayRecords = allRecords.stream()
                .filter(record -> {
                    if (record.getRecordDate() == null) return false;
                    LocalDateTime recordTime = record.getRecordDate();
                    return !recordTime.isBefore(startOfDay) && !recordTime.isAfter(endOfDay);
                })
                .collect(Collectors.toList());

        long todayRecordCount = todayRecords.size();
        long totalRecordCount = medicalRecordRepository.count();

        stats.put("todayRecordCount", todayRecordCount);
        stats.put("totalRecordCount", totalRecordCount);

        // 5. 最新活动（最近10条）
        List<Map<String, Object>> recentActivities = getRecentActivities();
        stats.put("recentActivities", recentActivities);

        return stats;
    }

    /**
     * 获取最新活动列表
     */
    private List<Map<String, Object>> getRecentActivities() {
        List<Map<String, Object>> activities = new java.util.ArrayList<>();

        // 获取最近的预约
        List<Appointment> recentAppointments = appointmentRepository.findAll().stream()
                .sorted((a, b) -> {
                    LocalDateTime timeA = a.getCreateTime() != null ? a.getCreateTime() : LocalDateTime.MIN;
                    LocalDateTime timeB = b.getCreateTime() != null ? b.getCreateTime() : LocalDateTime.MIN;
                    return timeB.compareTo(timeA);
                })
                .limit(5)
                .collect(Collectors.toList());

        for (Appointment apt : recentAppointments) {
            Map<String, Object> activity = new HashMap<>();
            activity.put("time", apt.getCreateTime() != null ? apt.getCreateTime() : LocalDateTime.now());
            activity.put("user", apt.getPatient() != null ? apt.getPatient().getRealName() : "未知用户");
            activity.put("type", "预约");
            activity.put("action", getAppointmentAction(apt.getStatus()));
            activity.put("details", apt.getPatient() != null ? 
                    "患者 " + apt.getPatient().getRealName() + " 预约了" + 
                    (apt.getDoctor() != null ? apt.getDoctor().getRealName() : "医生") + "的号" : "预约信息");
            activities.add(activity);
        }

        // 获取最近的病历
        List<MedicalRecord> recentRecords = medicalRecordRepository.findAll().stream()
                .sorted((a, b) -> {
                    LocalDateTime timeA = a.getRecordDate() != null ? a.getRecordDate() : LocalDateTime.MIN;
                    LocalDateTime timeB = b.getRecordDate() != null ? b.getRecordDate() : LocalDateTime.MIN;
                    return timeB.compareTo(timeA);
                })
                .limit(5)
                .collect(Collectors.toList());

        for (MedicalRecord record : recentRecords) {
            Map<String, Object> activity = new HashMap<>();
            activity.put("time", record.getRecordDate() != null ? record.getRecordDate() : LocalDateTime.now());
            activity.put("user", record.getDoctor() != null ? record.getDoctor().getRealName() : "未知医生");
            activity.put("type", "病历");
            activity.put("action", "创建病历");
            activity.put("details", record.getPatient() != null ? 
                    "为患者 " + record.getPatient().getRealName() + " 创建了病历" : "创建病历记录");
            activities.add(activity);
        }

        // 按时间排序并取前10条
        return activities.stream()
                .sorted((a, b) -> {
                    LocalDateTime timeA = (LocalDateTime) a.get("time");
                    LocalDateTime timeB = (LocalDateTime) b.get("time");
                    return timeB.compareTo(timeA);
                })
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * 获取医生仪表板的统计数据
     */
    public Map<String, Object> getDoctorDashboardStats(Long doctorId) {
        Map<String, Object> stats = new HashMap<>();

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        // 1. 今日预约统计
        List<Appointment> doctorAppointments = appointmentRepository.findByDoctorId(doctorId);
        List<Appointment> todayAppointments = doctorAppointments.stream()
                .filter(apt -> {
                    if (apt.getAppointmentTime() == null) return false;
                    LocalDateTime aptTime = apt.getAppointmentTime();
                    return !aptTime.isBefore(startOfDay) && !aptTime.isAfter(endOfDay);
                })
                .collect(Collectors.toList());

        long todayAppointmentCount = todayAppointments.size();
        long pendingCount = todayAppointments.stream()
                .filter(apt -> apt.getStatus() == AppointmentStatus.PENDING)
                .count();
        long completedCount = todayAppointments.stream()
                .filter(apt -> apt.getStatus() == AppointmentStatus.COMPLETED)
                .count();

        stats.put("todayAppointmentCount", todayAppointmentCount);
        stats.put("pendingAppointmentCount", pendingCount);
        stats.put("completedAppointmentCount", completedCount);

        // 2. 病历统计
        User doctor = userRepository.findById(doctorId).orElse(null);
        if (doctor != null) {
            List<MedicalRecord> doctorRecords = medicalRecordRepository.findByDoctor(doctor);
            long totalRecordCount = doctorRecords.size();
            
            List<MedicalRecord> monthRecords = doctorRecords.stream()
                    .filter(record -> {
                        if (record.getRecordDate() == null) return false;
                        return !record.getRecordDate().isBefore(firstDayOfMonth.atStartOfDay());
                    })
                    .collect(Collectors.toList());
            long monthRecordCount = monthRecords.size();

            stats.put("totalRecordCount", totalRecordCount);
            stats.put("monthRecordCount", monthRecordCount);
        } else {
            stats.put("totalRecordCount", 0L);
            stats.put("monthRecordCount", 0L);
        }

        // 3. 今日预约列表（前5条）
        List<Appointment> recentTodayAppointments = todayAppointments.stream()
                .sorted((a, b) -> {
                    LocalDateTime timeA = a.getAppointmentTime() != null ? a.getAppointmentTime() : LocalDateTime.MIN;
                    LocalDateTime timeB = b.getAppointmentTime() != null ? b.getAppointmentTime() : LocalDateTime.MIN;
                    return timeA.compareTo(timeB);
                })
                .limit(5)
                .collect(Collectors.toList());
        stats.put("todayAppointments", recentTodayAppointments);

        // 4. 待办事项（待处理的预约）
        List<Appointment> pendingAppointments = doctorAppointments.stream()
                .filter(apt -> apt.getStatus() == AppointmentStatus.PENDING)
                .sorted((a, b) -> {
                    LocalDateTime timeA = a.getAppointmentTime() != null ? a.getAppointmentTime() : LocalDateTime.MAX;
                    LocalDateTime timeB = b.getAppointmentTime() != null ? b.getAppointmentTime() : LocalDateTime.MAX;
                    return timeA.compareTo(timeB);
                })
                .limit(3)
                .collect(Collectors.toList());
        stats.put("pendingAppointments", pendingAppointments);

        // 5. 下一个排班
        List<Schedule> doctorSchedules = scheduleRepository.findByDoctorId(doctorId);
        Schedule nextSchedule = doctorSchedules.stream()
                .filter(schedule -> schedule.getDate() != null && !schedule.getDate().isBefore(today))
                .sorted((a, b) -> a.getDate().compareTo(b.getDate()))
                .findFirst()
                .orElse(null);
        
        if (nextSchedule != null) {
            stats.put("nextScheduleDate", nextSchedule.getDate());
            stats.put("nextScheduleShift", nextSchedule.getShiftType() != null ? nextSchedule.getShiftType().name() : "未知");
            // 简单的班次时间映射
            String shiftTime = "08:00-12:00";
            if (nextSchedule.getShiftType() != null) {
                switch (nextSchedule.getShiftType().name()) {
                    case "MORNING": shiftTime = "08:00-12:00"; break;
                    case "AFTERNOON": shiftTime = "14:00-18:00"; break;
                    case "EVENING": shiftTime = "18:00-22:00"; break;
                    default: shiftTime = "08:00-12:00";
                }
            }
            stats.put("nextScheduleTime", shiftTime);
        } else {
            stats.put("nextScheduleDate", null);
            stats.put("nextScheduleTime", "暂无排班");
        }

        return stats;
    }

    /**
     * 获取患者仪表板的统计数据
     */
    public Map<String, Object> getPatientDashboardStats(Long patientId) {
        Map<String, Object> stats = new HashMap<>();

        // 1. 预约统计
        List<Appointment> patientAppointments = appointmentRepository.findByPatientId(patientId);
        long totalAppointmentCount = patientAppointments.size();
        
        long pendingAppointmentCount = patientAppointments.stream()
                .filter(apt -> apt.getStatus() == AppointmentStatus.PENDING)
                .count();
        long completedAppointmentCount = patientAppointments.stream()
                .filter(apt -> apt.getStatus() == AppointmentStatus.COMPLETED)
                .count();

        stats.put("totalAppointmentCount", totalAppointmentCount);
        stats.put("pendingAppointmentCount", pendingAppointmentCount);
        stats.put("completedAppointmentCount", completedAppointmentCount);

        // 2. 病历统计
        User patient = userRepository.findById(patientId).orElse(null);
        if (patient != null) {
            List<MedicalRecord> patientRecords = medicalRecordRepository.findByPatient(patient);
            long totalRecordCount = patientRecords.size();
            stats.put("totalRecordCount", totalRecordCount);
        } else {
            stats.put("totalRecordCount", 0L);
        }

        // 3. 最近的预约（前3条）
        List<Appointment> recentAppointments = patientAppointments.stream()
                .sorted((a, b) -> {
                    LocalDateTime timeA = a.getAppointmentTime() != null ? a.getAppointmentTime() : LocalDateTime.MIN;
                    LocalDateTime timeB = b.getAppointmentTime() != null ? b.getAppointmentTime() : LocalDateTime.MIN;
                    return timeB.compareTo(timeA);
                })
                .limit(3)
                .collect(Collectors.toList());
        stats.put("recentAppointments", recentAppointments);

        return stats;
    }

    private String getAppointmentAction(AppointmentStatus status) {
        if (status == null) return "预约";
        switch (status) {
            case PENDING: return "待就诊";
            case COMPLETED: return "已完成";
            case CANCELLED: return "已取消";
            default: return "预约";
        }
    }
}

