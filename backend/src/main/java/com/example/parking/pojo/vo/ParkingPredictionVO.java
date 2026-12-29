package com.example.parking.pojo.vo;

import com.example.parking.pojo.entity.ParkingLot;
import lombok.Data;

@Data
public class ParkingPredictionVO {
    private Long id;
    private String ds;
    private Integer yhat;
    private Double probability;
    private ParkingLot parkingLot;
}
