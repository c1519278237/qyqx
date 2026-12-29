package com.example.parking.mapper;

import com.example.parking.pojo.entity.CarLifeArticle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CarLifeArticleMapper {
    @Select("SELECT * FROM car_life_articles ORDER BY create_time DESC")
    List<CarLifeArticle> getAllArticles();

    @Select("SELECT * FROM car_life_articles WHERE id = #{id}")
    CarLifeArticle getArticleById(Long id);
}
