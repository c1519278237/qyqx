package com.example.parking.service.Impl;

import com.example.parking.mapper.FeatureIconMapper;
import com.example.parking.pojo.entity.FeatureIcon;
import com.example.parking.service.FeatureIconService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class FeatureIconServiceImpl implements FeatureIconService {
    @Autowired
    private FeatureIconMapper featureIconMapper;

    @Override
    public List<FeatureIcon> getAllFeatureIcons() {
        return featureIconMapper.getAllFeatureIcons();
    }
}
