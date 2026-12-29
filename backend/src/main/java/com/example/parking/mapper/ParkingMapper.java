package com.example.parking.mapper;

import com.example.parking.pojo.entity.Parking;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ParkingMapper {
    @Select("select * from parking ")
    List<Parking> find();

    @Select("select * from parking order by time desc limit 1000")
    List<Parking> findLatest1000();

    @InsertProvider(type = ParkingProvider.class, method = "batchInsert")
    void batchInsert(@Param("parkingList") List<Parking> parkingList, @Param("parkingLotId") Long parkingLotId);

    List<Parking> getDetailsByParkingLotId(Long parkingLotId, LocalDateTime time);

    @Select("select * from parking where parking_lot_id = #{parkingLotId}")
    List<Parking> findLatest1000ByParkingLotId(Long parkingLotId);

    @Select("SELECT * FROM parking WHERE parking_lot_id = #{parkingLotId} ORDER BY time DESC LIMIT #{n}")
    List<Parking> findLatestNByParkingLotId(@Param("parkingLotId") Long parkingLotId, @Param("n") int n);

    @Select("SELECT DISTINCT parking_lot_id FROM parking ORDER BY parking_lot_id")
    List<Long> findAllParkingLotIds();
}
