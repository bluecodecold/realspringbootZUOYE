package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.Appointment;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.AppointmentService;
import com.example.springbootzuoye.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AppointmentPageController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private UserService userService;

    // 预约挂号页面
    @GetMapping("/appointment")
    public String appointmentPage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // 如果是患者，返回预约页面
        if (currentUser.getRole() == User.UserRole.PATIENT) {
            // 加载所有活跃的医生列表
            model.addAttribute("doctors", userService.getActiveUsersByRole(User.UserRole.DOCTOR));
            return "appointment/book";
        }
        
        // 其他角色重定向到管理页面
        return "redirect:/appointment/manage";
    }

    // 预约管理页面
    @GetMapping("/appointment/manage")
    public String appointmentManage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 根据角色加载不同的预约数据
        List<Appointment> appointments;
        switch (currentUser.getRole()) {
            case PATIENT:
                // 患者查看自己的预约
                appointments = appointmentService.findByPatientId(currentUser.getId());
                break;
            case DOCTOR:
                // 医生查看自己收到的预约
                appointments = appointmentService.findByDoctorId(currentUser.getId());
                break;
            case ADMIN:
            default:
                // 管理员查看所有预约
                appointments = appointmentService.findAll();
                break;
        }
        
        // 管理员需要医生列表用于编辑预约
        if (currentUser.getRole() == User.UserRole.ADMIN) {
            model.addAttribute("doctors", userService.getActiveUsersByRole(User.UserRole.DOCTOR));
        }

        model.addAttribute("appointments", appointments);
        return "appointment/manage";
    }
}

