package com.example.springbootzuoye.repository;

import com.example.springbootzuoye.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByIsActiveOrderByPublishTimeDesc(Boolean isActive);
    
    @Query("SELECT a FROM Announcement a WHERE a.isActive = true ORDER BY a.publishTime DESC")
    List<Announcement> findActiveAnnouncements();
    
    @Query("SELECT a FROM Announcement a WHERE a.title LIKE %?1% OR a.content LIKE %?1% AND a.isActive = true")
    List<Announcement> findByKeyword(String keyword);
}