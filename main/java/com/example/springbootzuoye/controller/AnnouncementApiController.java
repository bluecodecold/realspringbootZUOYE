package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.Announcement;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@RestController // ✅ 必须是 RestController
@RequestMapping("/api/announcements") // ✅ 这里定义了接口地址
public class AnnouncementApiController {

    @Autowired
    private AnnouncementService announcementService;

    // 发布公告
    @PostMapping
    public ResponseEntity<?> createAnnouncement(@RequestBody Announcement announcement, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getRole() != User.UserRole.ADMIN) {
            return ResponseEntity.status(403).body("无权操作");
        }

        // 设置发布人
        announcement.setPublisher(user);
        announcementService.saveAnnouncement(announcement);

        return ResponseEntity.ok("发布成功");
    }

    // 删除公告
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok("删除成功");
    }
}