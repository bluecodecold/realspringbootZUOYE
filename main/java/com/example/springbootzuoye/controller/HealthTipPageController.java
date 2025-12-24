package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.HealthTipService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Controller
public class HealthTipPageController {

    @Autowired
    private HealthTipService healthTipService;

    // 健康常识页面
    @GetMapping("/health-tip")
    public String healthTipPage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 加载活跃的健康常识列表（查看页面只显示活跃的，按创建时间倒序）
        List<com.example.springbootzuoye.entity.HealthTip> activeTips = healthTipService.getAllActiveHealthTips();
        // 按创建时间倒序排序（最新的在前）
        activeTips.sort((a, b) -> {
            if (a.getCreateTime() == null && b.getCreateTime() == null) return 0;
            if (a.getCreateTime() == null) return 1;
            if (b.getCreateTime() == null) return -1;
            return b.getCreateTime().compareTo(a.getCreateTime());
        });
        // 调试：打印健康常识数量
        System.out.println("健康常识查看页面加载，共 " + activeTips.size() + " 条活跃记录");
        model.addAttribute("healthTips", activeTips);
        // 加载所有分类（用于筛选）
        // 1. 预置常用分类，保证固定标签始终存在
        Set<String> categorySet = new LinkedHashSet<>();
        categorySet.add("日常护理");
        categorySet.add("疾病预防");
        categorySet.add("饮食营养");
        categorySet.add("心理健康");
        categorySet.add("急救常识");
        // 2. 合并数据库中的实际分类（去重，保持顺序）
        List<String> dbCategories = healthTipService.getCategoryNames();
        if (dbCategories != null) {
            for (String c : dbCategories) {
                if (c != null && !c.trim().isEmpty()) {
                    categorySet.add(c.trim());
                }
            }
        }
        model.addAttribute("categories", new ArrayList<>(categorySet));
        return "health-tip/index";
    }

    // 健康常识管理页面
    @GetMapping("/health-tip/manage")
    public String healthTipManage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        // 只有医生和管理员可以管理健康常识
        if (currentUser.getRole() == User.UserRole.DOCTOR || 
            currentUser.getRole() == User.UserRole.ADMIN) {
            // 加载健康常识列表（管理页面显示所有，按创建时间倒序）
            List<com.example.springbootzuoye.entity.HealthTip> allTips = healthTipService.getAllHealthTips();
            // 按创建时间倒序排序（最新的在前）
            allTips.sort((a, b) -> {
                if (a.getCreateTime() == null && b.getCreateTime() == null) return 0;
                if (a.getCreateTime() == null) return 1;
                if (b.getCreateTime() == null) return -1;
                return b.getCreateTime().compareTo(a.getCreateTime());
            });
            // 调试：打印健康常识数量
            System.out.println("健康常识管理页面加载，共 " + allTips.size() + " 条记录");
            model.addAttribute("tips", allTips);
            return "health-tip/manage";
        }

        return "redirect:/health-tip";
    }
}

