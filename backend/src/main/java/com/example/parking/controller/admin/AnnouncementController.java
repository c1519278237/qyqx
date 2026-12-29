package com.example.parking.controller.admin;

import com.example.parking.pojo.entity.Announcement;
import com.example.parking.service.AnnouncementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "公告管理")
@RestController
@RequestMapping("/admin/announcements")
public class AnnouncementController {

    @Resource
    private AnnouncementService announcementService;

    @ApiOperation(value = "获取所有公告", notes = "返回所有公告信息")
    @GetMapping
    public List<Announcement> getAllAnnouncements() {
        return announcementService.getAllAnnouncements();
    }

    @ApiOperation(value = "根据ID获取公告", notes = "根据公告ID返回公告信息")
    @GetMapping("/{id}")
    public Announcement getAnnouncementById(
            @ApiParam(value = "公告ID", required = true, example = "")
            @PathVariable Long id) {
        return announcementService.getAnnouncementById(id);
    }

    @ApiOperation(value = "创建公告", notes = "创建新的公告")
    @PostMapping
    public void createAnnouncement(
            @ApiParam(value = "公告对象", required = true)
            @RequestBody Announcement announcement) {
        announcementService.createAnnouncement(announcement);
    }

    @ApiOperation(value = "更新公告", notes = "根据公告ID更新公告信息")
    @PutMapping("/{id}")
    public void updateAnnouncement(
            @ApiParam(value = "公告ID", required = true, example = "")
            @PathVariable Long id,
            @ApiParam(value = "公告对象", required = true)
            @RequestBody Announcement announcement) {
        announcement.setId(id);
        announcementService.updateAnnouncement(announcement);
    }

    @ApiOperation(value = "删除公告", notes = "根据公告ID删除公告")
    @DeleteMapping("/{id}")
    public void deleteAnnouncement(
            @ApiParam(value = "公告ID", required = true, example = "")
            @PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
    }
}
