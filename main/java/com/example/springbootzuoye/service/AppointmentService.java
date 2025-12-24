package com.example.springbootzuoye.service;

import com.example.springbootzuoye.entity.Appointment;
import com.example.springbootzuoye.entity.AppointmentStatus;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.repository.AppointmentRepository;
import com.example.springbootzuoye.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    // 1. ✅ 给 AppointmentController 用的
    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    // 2. ✅ 【新增】给 MainController 用的 (解决你的报错)
    // 它的逻辑和 findAll 一模一样，只是为了兼容旧代码的方法名
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // 3. 根据患者ID查询
    public List<Appointment> findByPatientId(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    // 4. 根据医生ID查询
    public List<Appointment> findByDoctorId(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }

    // 5. 创建预约
    public void createAppointment(Long patientId, Appointment appointment) {
        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("患者不存在"));

        appointment.setPatient(patient);
        appointment.setStatus(AppointmentStatus.PENDING);
        if (appointment.getCreateTime() == null) {
            appointment.setCreateTime(LocalDateTime.now());
        }

        appointmentRepository.save(appointment);
    }

    // 6. 更新状态
    public void updateStatus(Long id, AppointmentStatus status) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预约不存在"));

        appt.setStatus(status);
        appointmentRepository.save(appt);
    }

    // 7. 根据ID获取预约
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
    }

    // 8. 更新预约信息
    public Appointment updateAppointment(Long id, Appointment appointmentDetails) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预约不存在"));

        // 更新允许修改的字段
        if (appointmentDetails.getAppointmentTime() != null) {
            appointment.setAppointmentTime(appointmentDetails.getAppointmentTime());
        }
        if (appointmentDetails.getSymptoms() != null) {
            appointment.setSymptoms(appointmentDetails.getSymptoms());
        }
        if (appointmentDetails.getStatus() != null) {
            appointment.setStatus(appointmentDetails.getStatus());
        }
        if (appointmentDetails.getDiagnosis() != null) {
            appointment.setDiagnosis(appointmentDetails.getDiagnosis());
        }
        if (appointmentDetails.getPrescription() != null) {
            appointment.setPrescription(appointmentDetails.getPrescription());
        }
        // 如果提供了医生ID，更新医生
        if (appointmentDetails.getDoctor() != null && appointmentDetails.getDoctor().getId() != null) {
            User doctor = userRepository.findById(appointmentDetails.getDoctor().getId())
                    .orElseThrow(() -> new RuntimeException("医生不存在"));
            appointment.setDoctor(doctor);
        }

        return appointmentRepository.save(appointment);
    }

    // 9. 删除预约
    public void deleteAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预约不存在"));
        appointmentRepository.delete(appointment);
    }
}