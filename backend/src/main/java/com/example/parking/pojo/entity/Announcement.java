package com.example.parking.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value = "Announcement", description = "公告信息")
@Data
@TableName("announcement")
public class Announcement {
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "公告ID", example = "")
    private Long id;

    @ApiModelProperty(value = "公告标题", example = "")
    private String title;

    @ApiModelProperty(value = "公告内容", example = "")
    private String content;

    @ApiModelProperty(value = "图片url", example = "")
    private String imageUrl;

    @ApiModelProperty(value = "创建时间", example = "")
    private String createTime;

    @ApiModelProperty(value = "更新时间", example = "")
    private String updateTime;
}
