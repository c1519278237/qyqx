package com.example.parking.service.Impl;

import com.example.parking.pojo.entity.Parking;
import com.example.parking.mapper.ParkingMapper;
import com.example.parking.service.ParkingService;
import com.example.parking.utils.AliOssUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ParkingServiceImpl implements ParkingService {
    @Autowired
    private ParkingMapper parkingMapper;

    @Autowired
    private AliOssUtil aliOssUtil;

    public List<Parking> findAll() {
        return parkingMapper.find();
    }

    public List<Parking> findLatest1000() {
        return parkingMapper.findLatest1000();
    }

    @Override
    public List<Parking> findLatest1000ByParkingLotId(Long parkingLotId) {
        List<Parking> parkingList = parkingMapper.findLatest1000ByParkingLotId(parkingLotId);
        return parkingList;
    }

    public String insertData(MultipartFile file, Long parkingLotId) {
        List<Parking> parkingList = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream()))) {
            String line;
            int lineCount = 0;
            while ((line = reader.readLine()) != null) {
                if (lineCount == 0) {
                    lineCount++;
                    continue;
                }
                String[] columns = line.split(",");
                Date time = new SimpleDateFormat("yyyy/MM/dd HH:mm").parse(columns[0]);
                int capacity = Integer.parseInt(columns[1]);

                Parking parking = new Parking();
                parking.setTime(time);
                parking.setCapacity(capacity);
                parking.setParkingLotId(parkingLotId);

                parkingList.add(parking);

                lineCount++;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        if (!parkingList.isEmpty()) {
            parkingMapper.batchInsert(parkingList, parkingLotId);
        }

        return null;
    }

    @Override
    public List<Parking> getDetailsByParkingLotId(Long parkingLotId, LocalDateTime time) {
        return parkingMapper.getDetailsByParkingLotId(parkingLotId, time);
    }

}
