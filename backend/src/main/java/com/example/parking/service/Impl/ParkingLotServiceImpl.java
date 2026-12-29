package com.example.parking.service.Impl;

import com.example.parking.pojo.entity.ParkingLot;
import com.example.parking.mapper.ParkingLotMapper;
import com.example.parking.pojo.vo.ParkingLotVO;
import com.example.parking.service.ParkingLotService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ParkingLotServiceImpl implements ParkingLotService {
    @Autowired
    private ParkingLotMapper parkingLotMapper;

    public List<ParkingLotVO> findAll() {
        List<ParkingLot> parkingLots = parkingLotMapper.findAll();
        List<ParkingLotVO> parkingLotVOS = newBeanUtils(parkingLots);
        return parkingLotVOS;
    }

    public ParkingLot find(Long id) {
        return parkingLotMapper.find(id);
    }

    @Override
    public List<ParkingLotVO> findByDistance(
            Double userLatitude, Double userLongitude, Integer page, Integer pageSize) {
        List<ParkingLot> parkingLots = parkingLotMapper.findByDistance(userLatitude, userLongitude, page, pageSize);
        return convertToVO(parkingLots);
    }

    private List<ParkingLotVO> convertToVO(List<ParkingLot> parkingLots) {
        List<ParkingLotVO> parkingLotVOS = new ArrayList<>();
        for (ParkingLot parkingLot : parkingLots) {
            ParkingLotVO parkingLotVO = new ParkingLotVO();
            BeanUtils.copyProperties(parkingLot, parkingLotVO);
            parkingLotVOS.add(parkingLotVO);
        }
        return parkingLotVOS;
    }

    private List<ParkingLotVO> newBeanUtils(List<ParkingLot> parkingLots){
        List<ParkingLotVO> parkingLotVOS = new ArrayList<>();
        for (ParkingLot parkingLot : parkingLots) {
            ParkingLotVO parkingLotVO = new ParkingLotVO();
            BeanUtils.copyProperties(parkingLot,parkingLotVO);
            parkingLotVOS.add(parkingLotVO);
        }
        return parkingLotVOS;
    }
}
