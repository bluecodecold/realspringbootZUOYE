package com.example.springbootzuoye.service;

import com.example.springbootzuoye.entity.Announcement;
import com.example.springbootzuoye.entity.User;
import com.example.springbootzuoye.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AnnouncementService {

    @Autowired
    private AnnouncementRepository announcementRepository;
    
    public Announcement createAnnouncement(Announcement announcement) {
        announcement.setPublishTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());
        return announcementRepository.save(announcement);
    }
    
    public Announcement updateAnnouncement(Long id, Announcement announcementDetails) {
        Announcement announcement = announcementRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("公告不存在"));
        
        announcement.setTitle(announcementDetails.getTitle());
        announcement.setContent(announcementDetails.getContent());
        announcement.setUpdateTime(LocalDateTime.now());
        
        return announcementRepository.save(announcement);
    }
    

    public Announcement getAnnouncementById(Long id) {
        return announcementRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("公告不存在"));
    }
    
    public List<Announcement> getAllActiveAnnouncements() {
        return announcementRepository.findActiveAnnouncements();
    }
    
    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findByIsActiveOrderByPublishTimeDesc(true);
    }
    
    public List<Announcement> searchAnnouncements(String keyword) {
        return announcementRepository.findByKeyword(keyword);
    }

    // 1. 保存/发布公告
    public void saveAnnouncement(Announcement announcement) {
        announcementRepository.save(announcement);
    }

    // 2. 删除公告
    public void deleteAnnouncement(Long id) {
        announcementRepository.deleteById(id);
    }
}