package com.example.parking.mapper;

import com.example.parking.pojo.entity.ParkingPrediction;
import com.example.parking.pojo.dto.ParkingPredictionDTO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ForecastMapper {

    @Insert("INSERT INTO parking_prediction (ds, yhat, yhat_lower, yhat_upper, probability, parking_lot_id) " +
            "VALUES (#{ds}, #{yhat}, #{yhatLower}, #{yhatUpper}, #{probability}, #{parkingLotId}) " +
            "ON DUPLICATE KEY UPDATE yhat=#{yhat}, yhat_lower=#{yhatLower}, " +
            "yhat_upper=#{yhatUpper}, probability=#{probability}")
    void upsert(ParkingPrediction parkingPrediction);

    @Select("SELECT * FROM parking_prediction")
    List<ParkingPrediction> getAllPredictions();

    @Select("select * from parking_prediction where parking_lot_id = #{parkinglotid} ORDER BY ds")
    List<ParkingPrediction> getPredictions(Long parkinglotid);

    List<ParkingPrediction> getProbabilityResult(String location);

    List<ParkingPrediction> getResultByLocationAndArrivalTime(ParkingPredictionDTO query);
}
