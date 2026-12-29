package com.example.parking.service;

import com.example.parking.pojo.entity.Parking;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

public interface ParkingService {

    List<Parking> findAll();

    List<Parking> findLatest1000();

    List<Parking> findLatest1000ByParkingLotId(Long parkingLotId);

    String insertData(MultipartFile file, Long parkingLotId);

    List<Parking> getDetailsByParkingLotId(Long parkingLotId, LocalDateTime time);

}
