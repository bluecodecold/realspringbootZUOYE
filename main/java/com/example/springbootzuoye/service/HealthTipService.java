package com.example.springbootzuoye.service;

import com.example.springbootzuoye.entity.HealthTip;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.repository.HealthTipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class HealthTipService {
    
    @Autowired
    private HealthTipRepository healthTipRepository;
    
    public HealthTip createHealthTip(HealthTip healthTip) {
        healthTip.setCreateTime(LocalDateTime.now());
        healthTip.setUpdateTime(LocalDateTime.now());
        healthTip.setViewCount(0);
        // 确保 isActive 为 true（如果未设置）
        if (healthTip.getIsActive() == null) {
            healthTip.setIsActive(true);
        }
        HealthTip saved = healthTipRepository.save(healthTip);
        // 调试：打印保存的健康常识信息
        System.out.println("健康常识已保存: ID=" + saved.getId() + ", 标题=" + saved.getTitle() + ", isActive=" + saved.getIsActive());
        return saved;
    }
    
    public HealthTip updateHealthTip(Long id, HealthTip tipDetails) {
        HealthTip tip = healthTipRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("健康常识不存在"));
        
        tip.setTitle(tipDetails.getTitle());
        tip.setContent(tipDetails.getContent());
        tip.setCategory(tipDetails.getCategory());
        tip.setUpdateTime(LocalDateTime.now());
        
        return healthTipRepository.save(tip);
    }
    
    public void deleteHealthTip(Long id) {
        HealthTip tip = healthTipRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("健康常识不存在"));
        
        tip.setIsActive(false);
        healthTipRepository.save(tip);
    }
    
    public HealthTip getHealthTipById(Long id) {
        HealthTip tip = healthTipRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("健康常识不存在"));
        
        tip.setViewCount(tip.getViewCount() + 1);
        return healthTipRepository.save(tip);
    }
    
    public List<HealthTip> getAllActiveHealthTips() {
        return healthTipRepository.findByIsActiveOrderByCreateTimeDesc(true);
    }
    
    public List<HealthTip> getHealthTipsByAuthor(User author) {
        return healthTipRepository.findByAuthor(author);
    }
    
    public List<HealthTip> getHealthTipsByCategory(String category) {
        return healthTipRepository.findByCategoryAndIsActive(category, true);
    }
    
    public List<HealthTip> getPopularHealthTips() {
        return healthTipRepository.findPopularTips();
    }
    
    public List<HealthTip> getAllCategories() {
        return healthTipRepository.findAllCategories().stream()
            .map(category -> {
                HealthTip tip = new HealthTip();
                tip.setCategory(category);
                return tip;
            })
            .toList();
    }
    
    public List<String> getCategoryNames() {
        return healthTipRepository.findAllCategories();
    }
    
    public List<HealthTip> searchHealthTips(String keyword) {
        return healthTipRepository.findByKeyword(keyword);
    }

    // 获取所有健康常识
    public List<HealthTip> getAllHealthTips() {
        // 调用 Repository 查数据库
        List<HealthTip> allTips = healthTipRepository.findAll();
        System.out.println("从数据库加载所有健康常识，共 " + allTips.size() + " 条");
        return allTips;
    }
}