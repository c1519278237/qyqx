package com.example.parking.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ParkingPrediction {
    private Long id;
    private String ds;
    private Double yhat;
    private Double yhatLower;
    private Double yhatUpper;
    private Double probability;
    private Long parkingLotId;
}
