package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfilePageController {

    @Autowired
    private UserService userService;

    // 用户资料页面（通用）
    @GetMapping("/user/profile")
    public String userProfile(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 根据角色重定向到对应的资料页面
        switch (currentUser.getRole()) {
            case PATIENT:
                return "redirect:/patient/profile";
            case DOCTOR:
                return "redirect:/doctor/profile";
            default:
                return "redirect:/dashboard";
        }
    }

    // 患者资料页面
    @GetMapping("/patient/profile")
    public String patientProfile(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 只有患者可以访问患者资料页面
        if (currentUser.getRole() == User.UserRole.PATIENT) {
            // 从数据库获取最新用户信息
            User user = userService.getUserById(currentUser.getId());
            if (user != null) {
                model.addAttribute("user", user);
            } else {
                model.addAttribute("user", currentUser);
            }
            return "patient/profile";
        }

        return "redirect:/dashboard";
    }

    // 医生资料页面
    @GetMapping("/doctor/profile")
    public String doctorProfile(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 只有医生可以访问医生资料页面
        if (currentUser.getRole() == User.UserRole.DOCTOR) {
            // 从数据库获取最新用户信息
            User user = userService.getUserById(currentUser.getId());
            if (user != null) {
                model.addAttribute("user", user);
            } else {
                model.addAttribute("user", currentUser);
            }
            return "doctor/profile";
        }

        return "redirect:/dashboard";
    }
}

