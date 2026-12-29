package com.example.parking.service;

import com.example.parking.pojo.dto.FeedbackDTO;
import com.example.parking.pojo.entity.Feedback;

import java.util.List;

public interface FeedbackService {

    void createFeedback(FeedbackDTO feedbackDTO);

    List<Feedback> getAllFeedback();
}
