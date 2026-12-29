package com.example.parking.mapper;

import com.example.parking.pojo.dto.FeedbackDTO;
import com.example.parking.pojo.entity.Feedback;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FeedbackMapper {

    @Insert("insert into feedback(user_id,message) values (#{userId},#{message})")
    void insert(FeedbackDTO feedbackDTO);

    @Select("SELECT * FROM feedback")
    List<Feedback> getAllFeedback();
}
