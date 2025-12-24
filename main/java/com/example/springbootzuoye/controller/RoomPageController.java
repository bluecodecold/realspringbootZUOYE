package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.RoomService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RoomPageController {

    @Autowired
    private RoomService roomService;

    // 病房管理页面
    @GetMapping("/room")
    public String roomPage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("rooms", roomService.findAll());
        RoomService.UsageSummary summary = roomService.usageSummary();
        model.addAttribute("roomUsageRate", summary.usageRate);
        model.addAttribute("occupiedBeds", summary.occupiedBeds);
        model.addAttribute("totalBeds", summary.totalBeds);

        return "room/manage";
    }

    // 病房管理页面（别名）
    @GetMapping("/room/manage")
    public String roomManage(HttpSession session, Model model) {
        return roomPage(session, model);
    }
}

