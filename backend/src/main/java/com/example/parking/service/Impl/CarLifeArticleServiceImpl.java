package com.example.parking.service.Impl;

import com.example.parking.mapper.CarLifeArticleMapper;
import com.example.parking.pojo.entity.CarLifeArticle;
import com.example.parking.service.CarLifeArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarLifeArticleServiceImpl implements CarLifeArticleService {
    @Autowired
    private CarLifeArticleMapper mapper;

    public List<CarLifeArticle> getAllArticles() {
        return mapper.getAllArticles();
    }

    public CarLifeArticle getArticleById(Long id) {
        return mapper.getArticleById(id);
    }
}
