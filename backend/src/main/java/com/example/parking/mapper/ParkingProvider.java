package com.example.parking.mapper;

import com.example.parking.pojo.entity.Parking;

import java.util.List;
import java.util.Map;

public class ParkingProvider {
    public String batchInsert(Map<String, Object> map) {
        List<Parking> parkingList = (List<Parking>) map.get("parkingList");
        Long parkingLotId = (Long) map.get("parkingLotId");

        StringBuilder sb = new StringBuilder();
        sb.append("INSERT INTO parking (time, capacity, parking_lot_id) VALUES ");

        for (int i = 0; i < parkingList.size(); i++) {
            sb.append("(#{parkingList[")
                    .append(i)
                    .append("].time}, #{parkingList[")
                    .append(i)
                    .append("].capacity}, ")
                    .append("#{parkingLotId})");

            if (i < parkingList.size() - 1) {
                sb.append(", ");
            }
        }

        return sb.toString();
    }
}
