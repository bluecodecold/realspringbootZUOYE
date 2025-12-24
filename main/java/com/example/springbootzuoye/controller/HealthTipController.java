package com.example.springbootzuoye.controller;

import com.example.springbootzuoye.entity.HealthTip;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.service.HealthTipService;
import com.example.springbootzuoye.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/health-tips")
public class HealthTipController {
    
    @Autowired
    private HealthTipService healthTipService;
    
    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<HealthTip> createHealthTip(@RequestBody HealthTip healthTip, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        healthTip.setAuthor(currentUser);

        // 👇👇👇【新增这段代码】👇👇👇
        // 如果前端没传分类，我们就给它设置一个默认值，防止报错
        if (healthTip.getCategory() == null || healthTip.getCategory().isEmpty()) {
            healthTip.setCategory("日常健康");
        }
        // 👆👆👆【新增结束】👆👆👆

        return ResponseEntity.ok(healthTipService.createHealthTip(healthTip));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<HealthTip> updateHealthTip(@PathVariable Long id, @RequestBody HealthTip tipDetails) {
        try {
            HealthTip updatedTip = healthTipService.updateHealthTip(id, tipDetails);
            return ResponseEntity.ok(updatedTip);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHealthTip(@PathVariable Long id) {
        try {
            healthTipService.deleteHealthTip(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<HealthTip> getHealthTip(@PathVariable Long id) {
        try {
            HealthTip tip = healthTipService.getHealthTipById(id);
            return ResponseEntity.ok(tip);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<HealthTip>> getAllActiveHealthTips() {
        List<HealthTip> tips = healthTipService.getAllActiveHealthTips();
        return ResponseEntity.ok(tips);
    }
    
    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<HealthTip>> getAuthorHealthTips(@PathVariable Long authorId) {
        User author = userService.findById(authorId)
            .orElseThrow(() -> new RuntimeException("医生不存在"));
        List<HealthTip> tips = healthTipService.getHealthTipsByAuthor(author);
        return ResponseEntity.ok(tips);
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<HealthTip>> getHealthTipsByCategory(@PathVariable String category) {
        List<HealthTip> tips = healthTipService.getHealthTipsByCategory(category);
        return ResponseEntity.ok(tips);
    }
    
    @GetMapping("/popular")
    public ResponseEntity<List<HealthTip>> getPopularHealthTips() {
        List<HealthTip> tips = healthTipService.getPopularHealthTips();
        return ResponseEntity.ok(tips);
    }
    
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        List<String> categories = healthTipService.getCategoryNames();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<HealthTip>> searchHealthTips(@RequestParam String keyword) {
        List<HealthTip> tips = healthTipService.searchHealthTips(keyword);
        return ResponseEntity.ok(tips);
    }
}