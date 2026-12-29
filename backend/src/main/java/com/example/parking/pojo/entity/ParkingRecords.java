package com.example.parking.pojo.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParkingRecords {
    private Long id;
    private Long parkingLotId;
    @ApiModelProperty("车牌")
    private String licensePlate;
    @ApiModelProperty("进场时间")
    private String entryTime;
    @ApiModelProperty("出场时间")
    private String exitTime;
    @ApiModelProperty("总金额")
    private Double totalCost;
    @ApiModelProperty("0:未支付 1:已支付")
    private Integer paymentStatus;
    private String lastUpdate;
    @ApiModelProperty("0:正常 1:已删除")
    private Integer isDeleted;

    public static final Integer UNPAID = 0 ;
    public static final Integer PAID = 1 ;

    public static final Integer UNDELETED = 0 ;
    public static final Integer DELETED = 1 ;

}
