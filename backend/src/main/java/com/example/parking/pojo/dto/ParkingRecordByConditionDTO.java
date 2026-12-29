package com.example.parking.pojo.dto;

import com.example.parking.pojo.entity.PageInfoHelper;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ParkingRecordByConditionDTO extends PageInfoHelper {
    @ApiModelProperty("车牌")
    private String licensePlate;
    @ApiModelProperty("进场时间")
    private String entryTime;
    @ApiModelProperty("出场时间")
    private String exitTime;
    @ApiModelProperty("0:未支付 1:已支付")
    private Integer paymentStatus;
    @ApiModelProperty("0:正常 1:已删除")
    private Integer isDeleted;

    public ParkingRecordByConditionDTO(String licensePlate){
        this.licensePlate = licensePlate;
    }
}
