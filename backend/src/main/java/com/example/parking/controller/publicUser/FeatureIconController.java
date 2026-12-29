package com.example.parking.controller.publicUser;

import com.example.parking.pojo.entity.FeatureIcon;
import com.example.parking.service.FeatureIconService;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/featureicon")
@Api(tags = "功能图标区")
@Slf4j
public class FeatureIconController {
    @Autowired
    private FeatureIconService featureIconService;

    @GetMapping
    @ApiOperation("查询所有的功能图标")
    public Result<List<FeatureIcon>> getAllFeatureIcons() {
        return Result.success(featureIconService.getAllFeatureIcons());
    }
}
