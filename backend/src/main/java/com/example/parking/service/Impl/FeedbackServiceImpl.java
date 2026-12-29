package com.example.parking.service.Impl;

import com.example.parking.context.BaseContext;
import com.example.parking.mapper.FeedbackMapper;
import com.example.parking.pojo.dto.FeedbackDTO;
import com.example.parking.pojo.entity.Feedback;
import com.example.parking.service.FeedbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class FeedbackServiceImpl implements FeedbackService {
    @Autowired
    private FeedbackMapper feedbackMapper;

    @Override
    public void createFeedback(FeedbackDTO feedbackDTO) {
        Long userId = BaseContext.getCurrentId();
        feedbackDTO.setUserId(userId);
        if(feedbackDTO.getMessage()== null){
              throw new RuntimeException("评论内容不能为空");
        }
        feedbackMapper.insert(feedbackDTO);
    }

    @Override
    public List<Feedback> getAllFeedback() {
        return feedbackMapper.getAllFeedback();
    }
}
