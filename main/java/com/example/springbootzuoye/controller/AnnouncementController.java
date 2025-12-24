package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.Announcement;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.AnnouncementService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller; // 👈 注意：这里必须是 Controller，不能是 RestController
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller // ✅ 这是一个页面控制器，负责返回 HTML
// ❌ 删掉 @RequestMapping("/api/announcements")，因为那是 API 用的，这里是页面
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    // 1. 公告列表页 (所有人都可见)
    // 对应 URL: http://localhost:8080/announcement
    @GetMapping("/announcement")
    public String viewAnnouncements(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/login";
        }

        // 获取公告列表
        List<Announcement> list = announcementService.getAllAnnouncements();
        model.addAttribute("announcements", list);

        // 👉 指向 templates/announcement/list.html
        return "announcement/list";
    }

    // 2. 公告管理页 (只有管理员可见)
    // 对应 URL: http://localhost:8080/announcement/manage
    @GetMapping("/announcement/manage")
    public String manageAnnouncements(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");

        // 权限检查
        if (user == null || user.getRole() != User.UserRole.ADMIN) {
            return "redirect:/dashboard";
        }

        // 获取公告列表
        List<Announcement> list = announcementService.getAllAnnouncements();
        model.addAttribute("announcements", list);

        // 👉 指向 templates/announcement/manage.html
        return "announcement/manage";
    }

    // ❌ 以前的 create, update, delete 方法统统不要放在这里！
    // ✅ 它们已经在 AnnouncementApiController.java 里了
}