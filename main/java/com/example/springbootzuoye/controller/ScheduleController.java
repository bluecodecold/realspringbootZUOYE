package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.Schedule;
import com.example.springbootzuoye.entity.ScheduleStatus;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.ScheduleService;
import com.example.springbootzuoye.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 与前端 /api/schedule 调用保持一致的排班接口。
 */
@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private UserService userService;

    // 管理员新增排班
    @PostMapping("/add")
    public ResponseEntity<?> addSchedule(@RequestBody Schedule schedule, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无操作权限");
        }

        if (schedule.getDoctor() == null || schedule.getDoctor().getId() == null) {
            return ResponseEntity.badRequest().body("缺少医生信息");
        }

        User doctor = userService.findById(schedule.getDoctor().getId()).orElse(null);
        if (doctor == null) {
            return ResponseEntity.badRequest().body("医生不存在");
        }

        schedule.setDoctor(doctor);
        schedule.setStatus(ScheduleStatus.NORMAL);
        if (schedule.getBookedCount() == null) {
            schedule.setBookedCount(0);
        }
        if (schedule.getMaxCount() == null) {
            schedule.setMaxCount(20);
        }

        scheduleService.save(schedule);
        return ResponseEntity.ok().build();
    }

    // 医生申请请假
    @PostMapping("/leave")
    public ResponseEntity<?> applyLeave(@RequestBody LeaveRequest request, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.DOCTOR) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无操作权限");
        }

        if (request.getScheduleId() == null) {
            return ResponseEntity.badRequest().body("缺少排班ID");
        }

        scheduleService.applyForLeave(request.getScheduleId(), request.getReason());
        return ResponseEntity.ok().build();
    }

    // 管理员批准请假
    @PostMapping("/approve-leave/{id}")
    public ResponseEntity<?> approveLeave(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无操作权限");
        }

        if (scheduleService.approveLeave(id) != null) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    // 管理员驳回请假
    @PostMapping("/reject-leave/{id}")
    public ResponseEntity<?> rejectLeave(@PathVariable Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("无操作权限");
        }

        if (scheduleService.rejectLeave(id) != null) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }

    // 简单的请假请求体
    public static class LeaveRequest {
        private Long scheduleId;
        private String reason;

        public Long getScheduleId() {
            return scheduleId;
        }

        public void setScheduleId(Long scheduleId) {
            this.scheduleId = scheduleId;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}


