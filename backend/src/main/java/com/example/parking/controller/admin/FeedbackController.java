package com.example.parking.controller.admin;

import com.example.parking.pojo.dto.FeedbackDTO;
import com.example.parking.pojo.entity.Feedback;
import com.example.parking.service.FeedbackService;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminFeedbackController")
@RequestMapping("/admin/feedback")
@Api(tags = "管理端反馈")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping("/all")
    @ApiOperation("获取所有反馈")
    public List<Feedback> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }
}
