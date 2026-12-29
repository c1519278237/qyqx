package com.example.parking.pojo.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AdminDTO {
    private Long id;

    private String name;

    private String password;

    private String phone;

    private Integer sex;

    @ApiModelProperty(value = "是否删除 0 未删除 1 已删除")
    private Integer isDeleted;
}
