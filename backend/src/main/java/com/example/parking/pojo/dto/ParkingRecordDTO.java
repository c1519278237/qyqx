package com.example.parking.pojo.dto;

import com.example.parking.pojo.entity.PageInfoHelper;
import lombok.Data;

@Data
public class ParkingRecordDTO extends PageInfoHelper {
    private Long parkingLotId;
}
