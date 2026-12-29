package com.example.parking.service;

import com.example.parking.pojo.dto.ParkingPredictionDTO;
import com.example.parking.pojo.entity.Parking;
import com.example.parking.pojo.entity.ParkingPrediction;
import com.example.parking.pojo.vo.ParkingPredictionVO;
import org.springframework.core.io.Resource;

import java.io.File;
import java.util.List;

public interface ForecastService {
    List<Parking> getAllParkingData();
    File createCSVFile(List<Parking> parkingList);

    byte[] sendCSVToAPI(File csvFile) ;
    List<ParkingPrediction> parseResponse(byte[] result);

    void saveToDB(List<ParkingPrediction> predictionList);

    File saveResponseToFile(byte[] result);

    Resource createResource(File file);

    List<ParkingPrediction> getAllParkingPredictions();

    List<ParkingPredictionVO> getParkingPredictions(Long parkinglotid);

    List<ParkingPredictionVO> getResult(String location);

    List<ParkingPrediction> getResultByLocationAndArrivalTime(String location, String arrivalTime);

    List<ParkingPredictionVO> getResultAndSort(ParkingPredictionDTO parkingPredictionDTO);

    void forecastAllParkingLotsWithN(int n);
}
