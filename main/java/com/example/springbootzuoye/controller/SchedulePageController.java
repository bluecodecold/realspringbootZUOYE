package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.ScheduleService;
import com.example.springbootzuoye.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SchedulePageController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private UserService userService;

    // 排班管理页面
    @GetMapping("/schedule")
    public String schedulePage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 准备排班数据
        if (currentUser.getRole() == User.UserRole.DOCTOR) {
            model.addAttribute("schedules", scheduleService.findByDoctorId(currentUser.getId()));
        } else if (currentUser.getRole() == User.UserRole.ADMIN) {
            model.addAttribute("schedules", scheduleService.findAll());
            model.addAttribute("leaveRequests", scheduleService.findPendingLeaves());
            model.addAttribute("doctors", userService.getActiveUsersByRole(User.UserRole.DOCTOR));
        }

        return "schedule/manage";
    }

    // 排班管理页面（别名）
    @GetMapping("/schedule/manage")
    public String scheduleManage(HttpSession session, Model model) {
        return schedulePage(session, model);
    }
}

