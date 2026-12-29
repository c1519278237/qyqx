package com.example.parking.mapper;

import com.example.parking.pojo.entity.FeatureIcon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FeatureIconMapper {
    List<FeatureIcon> getAllFeatureIcons();
}
