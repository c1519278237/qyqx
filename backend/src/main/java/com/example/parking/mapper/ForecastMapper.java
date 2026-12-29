package com.example.parking.mapper;

import com.example.parking.pojo.entity.ParkingPrediction;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ForecastMapper {

    @Insert("INSERT INTO parking_prediction (ds, yhat, yhat_lower, yhat_upper, probability, parking_lot_id) " +
            "VALUES (#{ds}, #{yhat}, #{yhatLower}, #{yhatUpper}, #{probability}, #{parkingLotId})")
    void insert(ParkingPrediction parkingPrediction);

    @Select("SELECT * FROM parking_prediction")
    List<ParkingPrediction> getAllPredictions();

    @Select("select * from parking_prediction where parking_lot_id = #{parkinglotid}")
    List<ParkingPrediction> getPredictions(Long parkinglotid);

    List<ParkingPrediction> getProbabilityResult(String location);

    List<ParkingPrediction> getResultByLocationAndArrivalTime(String location, String arrivalTime);
}
