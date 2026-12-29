package com.example.parking.controller.publicUser;

import com.example.parking.pojo.entity.Announcement;
import com.example.parking.service.AnnouncementService;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "公告管理")
@RestController("userAnnouncementController")
@RequestMapping("/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @ApiOperation(value = "获取所有公告", notes = "返回所有公告信息")
    @GetMapping
    public Result<List<Announcement>> getAllAnnouncements() {
        return Result.success(announcementService.getAllAnnouncements());
    }

    @ApiOperation(value = "根据ID获取公告", notes = "根据公告ID返回公告信息")
    @GetMapping("/{id}")
    public Result<Announcement> getAnnouncementById(
            @ApiParam(value = "公告ID", required = true, example = "")
            @PathVariable Long id) {
        return Result.success(announcementService.getAnnouncementById(id));
    }
}
