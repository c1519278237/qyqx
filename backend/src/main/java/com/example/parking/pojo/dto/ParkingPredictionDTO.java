package com.example.parking.pojo.dto;

import com.example.parking.pojo.entity.PageInfoHelper;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ParkingPredictionDTO extends PageInfoHelper {
    private String location;
    private String arrivalTime;
    private Integer sortType;
}
