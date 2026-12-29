package com.example.parking.mapper;

import com.example.parking.pojo.dto.ParkingRecordByConditionDTO;
import com.example.parking.pojo.dto.ParkingRecordDTO;
import com.example.parking.pojo.entity.ParkingRecords;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ParkingRecordsMapper {

    @Select("select * from parking_records where parking_lot_id = #{parkingLotId} and is_deleted = 0")
    List<ParkingRecords> list(ParkingRecordDTO parkingRecordDTO);

    @Select("select * from parking_records where is_deleted = 0")
    List<ParkingRecords> listAll();

    List<ParkingRecords> listByCondition(ParkingRecordByConditionDTO parkingRecordByConditionDTO);

    void updateByCondition(ParkingRecords parkingRecords);
}
