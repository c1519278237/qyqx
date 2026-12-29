package com.example.parking.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeatureIcon {
    private Integer id;
    private String name;
    private String iconPath;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
