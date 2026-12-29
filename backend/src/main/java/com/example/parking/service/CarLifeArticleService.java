package com.example.parking.service;

import com.example.parking.pojo.entity.CarLifeArticle;

import java.util.List;

public interface CarLifeArticleService {
    List<CarLifeArticle> getAllArticles();

    CarLifeArticle getArticleById(Long id);
}
