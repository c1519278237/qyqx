package com.example.parking.service.Impl;

import com.example.parking.mapper.ParkingRecordsMapper;
import com.example.parking.pojo.dto.ParkingRecordByConditionDTO;
import com.example.parking.pojo.dto.ParkingRecordDTO;
import com.example.parking.pojo.entity.ParkingRecords;
import com.example.parking.service.ParkingRecordsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParkingRecordsServiceImpl implements ParkingRecordsService {
    @Autowired
    private ParkingRecordsMapper parkingRecordsMapper;

    @Override
    public List<ParkingRecords> list(ParkingRecordDTO parkingRecordDTO) {
        List<ParkingRecords> parkingRecords = parkingRecordsMapper.list(parkingRecordDTO);
        return parkingRecords;
    }

    @Override
    public List<ParkingRecords> listAll() {
        List<ParkingRecords> parkingRecords = parkingRecordsMapper.listAll();
        return parkingRecords;
    }

    @Override
    public List<ParkingRecords> listByCondition(ParkingRecordByConditionDTO
                                                            parkingRecordByConditionDTO) {
        List<ParkingRecords> parkingRecordsList =
                parkingRecordsMapper.listByCondition(parkingRecordByConditionDTO);
        return parkingRecordsList;
    }

    @Override
    public void updateByCondition(ParkingRecords parkingRecords) {
        if (parkingRecords == null) {
            throw new RuntimeException("参数错误");
        }
        parkingRecordsMapper.updateByCondition(parkingRecords);
    }
}
