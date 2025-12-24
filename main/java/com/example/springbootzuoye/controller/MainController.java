package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.AnnouncementService;
import com.example.springbootzuoye.service.DashboardService;
import com.example.springbootzuoye.service.HealthTipService;
import com.example.springbootzuoye.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller
public class MainController {

    @Autowired
    private UserService userService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private HealthTipService healthTipService;

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "logout", required = false) String logout) {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        switch (currentUser.getRole()) {
            case DOCTOR:
                return "redirect:/doctor/dashboard";
            case PATIENT:
                return "redirect:/patient/dashboard";
            case ADMIN:
                return "redirect:/admin/dashboard";
            default:
                return "dashboard";
        }
    }

    // ... (保留你原有的 patient/doctor/admin dashboard 方法) ...

    @GetMapping("/patient/dashboard")
    public String patientDashboard(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.PATIENT) {
            return "redirect:/login";
        }

        // 加载患者统计数据
        Map<String, Object> stats = dashboardService.getPatientDashboardStats(currentUser.getId());
        model.addAllAttributes(stats);

        // 加载健康小知识（最近5条）
        model.addAttribute("healthTips", healthTipService.getAllActiveHealthTips().stream()
                .limit(5)
                .collect(java.util.stream.Collectors.toList()));

        // 加载最新公告（最近1条）
        model.addAttribute("latestAnnouncement", announcementService.getAllAnnouncements().stream()
                .findFirst()
                .orElse(null));

        return "patient/dashboard";
    }

    @GetMapping("/doctor/dashboard")
    public String doctorDashboard(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.DOCTOR) {
            return "redirect:/login";
        }

        // 加载医生统计数据
        Map<String, Object> stats = dashboardService.getDoctorDashboardStats(currentUser.getId());
        model.addAllAttributes(stats);

        return "doctor/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.ADMIN) {
            return "redirect:/login";
        }

        // 加载统计数据
        Map<String, Object> stats = dashboardService.getAdminDashboardStats();
        model.addAllAttributes(stats);

        // 系统信息
        Runtime runtime = Runtime.getRuntime();
        long totalMem = runtime.totalMemory() / (1024 * 1024);
        long usedMem = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        double memUsagePercent = (usedMem * 100.0 / totalMem);
        
        model.addAttribute("totalMem", totalMem);
        model.addAttribute("usedMem", usedMem);
        model.addAttribute("memUsagePercent", Math.round(memUsagePercent * 10.0) / 10.0);
        model.addAttribute("cpuUsage", getCpuUsage());
        
        return "admin/dashboard";
    }

    private double getCpuUsage() {
        // 简单的CPU使用率估算（实际项目中可以使用更精确的方法）
        Runtime runtime = Runtime.getRuntime();
        long totalMem = runtime.totalMemory();
        long freeMem = runtime.freeMemory();
        long usedMem = totalMem - freeMem;
        return Math.min(100, (usedMem * 100.0 / totalMem) * 1.5); // 简单估算
    }

    // ==========================================
    // 5. 新增：用户管理页面接口
    // ==========================================
    @GetMapping("/admin/users")
    public String userManagement(HttpSession session, Model model) {
        // 权限检查
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.ADMIN) {
            return "redirect:/login";
        }

        // 查询所有用户并放入 Model
        List<User> userList = userService.getAllUsers();
        model.addAttribute("users", userList);

        // 返回模板 templates/admin/users.html
        return "admin/users";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}