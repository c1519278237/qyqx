package com.example.parking.pojo.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingLot {
    @ApiModelProperty(value = "停车场ID")
    private Long id;

    @ApiModelProperty(value = "停车场UUID")
    private String parkUuid;

    @ApiModelProperty(value = "停车场名称")
    private String name;

    @ApiModelProperty(value = "停车场类型")
    private String parkType;

    @ApiModelProperty(value = "所在省份名称")
    private String provinceName;

    @ApiModelProperty(value = "城市名称")
    private String cityName;

    @ApiModelProperty(value = "所在区域名称")
    private String areaName;

    @ApiModelProperty(value = "详细地址")
    private String address;

    @ApiModelProperty(value = "经度")
    private Double longitude;

    @ApiModelProperty(value = "纬度")
    private Double latitude;

    @ApiModelProperty(value = "停车位总数")
    private Integer total;

    @ApiModelProperty(value = "剩余停车位数量")
    private Integer leftNum;

    @ApiModelProperty(value = "停车费用")
    private Double price;

    @ApiModelProperty(value = "停车费用单位")
    private String priceUnit;

    @ApiModelProperty(value = "停车费用描述")
    private String priceDesc;

    @ApiModelProperty(value = "是否需要预定")
    private String isDestine;

    @ApiModelProperty(value = "预定价格")
    private Double reservePrice;

    @ApiModelProperty(value = "区域ID")
    private Long regionId;

    @ApiModelProperty(value = "时区ID")
    private String timezoneId;

    @ApiModelProperty(value = "邮政编码")
    private String postcode;

    @ApiModelProperty(value = "国家")
    private String country;

    @ApiModelProperty(value = "更新时间")
    private String updateTime;

    @ApiModelProperty(value = "停车场状态")
    private String parkStatus;

    @ApiModelProperty(value = "支付方式")
    private String payment;

    @ApiModelProperty(value = "距离")
    private Double distance;

    @ApiModelProperty(value = "联系电话")
    private String dial;

    @ApiModelProperty(value = "营业时间")
    private String openingTimes;

    @ApiModelProperty(value = "最大车高")
    private Double height;

    public ParkingLot(Long id,String address){
        this.id = id;
        this.address = address;
    }

}
