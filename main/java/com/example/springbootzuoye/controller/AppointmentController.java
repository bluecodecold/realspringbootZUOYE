package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.Appointment;
import com.example.springbootzuoye.entity.AppointmentStatus;
import com.example.springbootzuoye.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    // 1. 获取某个患者的所有预约 (GET /api/appointments?patientId=1)
    @GetMapping
    public List<Appointment> getAppointments(@RequestParam(required = false) Long patientId) {
        if (patientId != null) {
            return appointmentService.findByPatientId(patientId);
        }
        return appointmentService.findAll();
    }

    // 2. 创建新预约 (POST /api/appointments?patientId=1)
    @PostMapping
    public ResponseEntity<?> createAppointment(@RequestParam Long patientId,
                                               @RequestBody Appointment appointment) {
        try {
            appointmentService.createAppointment(patientId, appointment);
            return ResponseEntity.ok("预约成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("预约失败: " + e.getMessage());
        }
    }

    // 3. 获取单个预约详情
    @GetMapping("/{id}")
    public ResponseEntity<?> getAppointment(@PathVariable Long id) {
        try {
            Appointment appointment = appointmentService.getAppointmentById(id);
            return ResponseEntity.ok(appointment);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // 4. ✅ 更新状态 (PUT /api/appointments/{id}/status)
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestParam AppointmentStatus status) {
        try {
            appointmentService.updateStatus(id, status);
            return ResponseEntity.ok("状态更新成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 5. 更新预约信息
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAppointment(@PathVariable Long id,
                                               @RequestBody Appointment appointmentDetails) {
        try {
            Appointment updated = appointmentService.updateAppointment(id, appointmentDetails);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 6. 删除预约
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAppointment(@PathVariable Long id) {
        try {
            appointmentService.deleteAppointment(id);
            return ResponseEntity.ok("删除成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}