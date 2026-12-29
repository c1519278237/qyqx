package com.example.parking.service;

import com.example.parking.pojo.dto.ParkingPredictionDTO;
import com.example.parking.pojo.vo.ParkingPredictionVO;
import java.util.List;

public interface ForecastService {
    List<ParkingPredictionVO> getParkingPredictions(Long parkinglotid);
    List<ParkingPredictionVO> getResult(String location);
    List<ParkingPredictionVO> getResultAndSort(ParkingPredictionDTO query);
    void forecastAllParkingLotsWithN(int n);
}
