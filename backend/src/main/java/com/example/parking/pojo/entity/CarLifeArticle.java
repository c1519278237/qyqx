package com.example.parking.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.sql.Timestamp;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarLifeArticle {
    private Long id;
    private String title;
    private String content;
    private String imageUrl;
    private Timestamp createTime;
}
