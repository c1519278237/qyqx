package com.example.parking.service;

import com.example.parking.pojo.dto.ParkingRecordByConditionDTO;
import com.example.parking.pojo.dto.ParkingRecordDTO;
import com.example.parking.pojo.entity.ParkingRecords;
import com.example.parking.utils.Result;

import java.util.List;

public interface ParkingRecordsService {

    List<ParkingRecords> list(ParkingRecordDTO parkingRecordDTO);

    List<ParkingRecords> listAll();

    List<ParkingRecords> listByCondition(ParkingRecordByConditionDTO parkingRecordByConditionDTO);

    void updateByCondition(ParkingRecords parkingRecords);
}
