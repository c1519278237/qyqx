package com.example.parking.pojo.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PageInfoHelper {
    @ApiModelProperty(value = "页码，默认为1", example = "")
    private Integer page;
    @ApiModelProperty(value = "每页大小，默认为10", example = "")
    private Integer pageSize;

    public PageInfoHelper(){
        this.page = 1;
        this.pageSize = 10;
    }
}
