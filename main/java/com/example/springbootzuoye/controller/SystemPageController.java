package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;

@Controller
public class SystemPageController {

    // 系统管理页面
    @GetMapping("/admin/system")
    public String systemPage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 只有管理员可以访问系统管理页面
        if (currentUser.getRole() == User.UserRole.ADMIN) {
            // 添加系统信息到模型
            model.addAttribute("osName", System.getProperty("os.name"));
            model.addAttribute("javaVersion", System.getProperty("java.version"));
            
            // 计算内存使用情况
            Runtime runtime = Runtime.getRuntime();
            long totalMem = runtime.totalMemory() / (1024 * 1024); // MB
            long freeMem = runtime.freeMemory() / (1024 * 1024); // MB
            long usedMem = totalMem - freeMem;
            
            model.addAttribute("totalMem", totalMem);
            model.addAttribute("usedMem", usedMem);
            model.addAttribute("serverTime", LocalDateTime.now());
            
            return "admin/system";
        }

        return "redirect:/dashboard";
    }
}

