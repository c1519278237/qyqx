package com.example.parking.controller.user;

import com.example.parking.pojo.entity.CarLifeArticle;
import com.example.parking.service.CarLifeArticleService;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/car-life-articles")
@Api(tags = "车生活")
public class CarLifeArticleController {
    @Autowired
    private CarLifeArticleService service;

    @GetMapping
    public Result<List<CarLifeArticle>> getAllArticles() {
        return Result.success(service.getAllArticles());
    }

    @GetMapping("/{id}")
    public Result<CarLifeArticle> getArticleById(@PathVariable Long id) {
        return Result.success(service.getArticleById(id));
    }
}
