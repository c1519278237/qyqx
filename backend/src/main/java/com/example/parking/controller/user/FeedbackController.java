package com.example.parking.controller.user;

import com.example.parking.pojo.dto.FeedbackDTO;
import com.example.parking.pojo.entity.Feedback;
import com.example.parking.service.FeedbackService;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("userFeedbackController")
@RequestMapping("/user/feedback")
@Api(tags = "用户端反馈")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping("/create")
    @ApiOperation("发送反馈")
    public Result createFeedback(@RequestBody FeedbackDTO feedbackDTO){
        feedbackService.createFeedback(feedbackDTO);
        return Result.success();
    }

}
