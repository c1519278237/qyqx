package com.example.parking.service;

import com.example.parking.pojo.entity.Announcement;

import java.util.List;

public interface AnnouncementService {
    List<Announcement> getAllAnnouncements();
    Announcement getAnnouncementById(Long id);
    void createAnnouncement(Announcement announcement);
    void updateAnnouncement(Announcement announcement);
    void deleteAnnouncement(Long id);
}
