package com.example.springbootzuoye.repository;

import com.example.springbootzuoye.entity.HealthTip;
import com.example.springbootzuoye.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HealthTipRepository extends JpaRepository<HealthTip, Long> {
    List<HealthTip> findByAuthor(User author);
    List<HealthTip> findByCategory(String category);
    List<HealthTip> findByCategoryAndIsActive(String category, Boolean isActive);
    List<HealthTip> findByIsActiveOrderByCreateTimeDesc(Boolean isActive);
    
    @Query("SELECT h FROM HealthTip h WHERE h.isActive = true ORDER BY h.viewCount DESC")
    List<HealthTip> findPopularTips();
    
    @Query("SELECT h FROM HealthTip h WHERE h.title LIKE %?1% OR h.content LIKE %?1% AND h.isActive = true")
    List<HealthTip> findByKeyword(String keyword);
    
    @Query("SELECT DISTINCT h.category FROM HealthTip h WHERE h.isActive = true")
    List<String> findAllCategories();
}