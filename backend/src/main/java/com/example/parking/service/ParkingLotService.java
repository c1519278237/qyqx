package com.example.parking.service;

import com.example.parking.pojo.entity.ParkingLot;
import com.example.parking.pojo.vo.ParkingLotVO;

import java.util.List;

public interface ParkingLotService {

    List<ParkingLotVO> findAll();

    ParkingLot find(Long id);

    List<ParkingLotVO> findByDistance(Double userLatitude, Double userLongitude, Integer page, Integer pageSize);
}
