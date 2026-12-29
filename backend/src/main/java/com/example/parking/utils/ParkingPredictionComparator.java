package com.example.parking.utils;

import com.example.parking.pojo.entity.ParkingPrediction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;

@Data
public class ParkingPredictionComparator implements Comparator<ParkingPrediction> {

    private double currentTimestamp;

    @Override
    public int compare(ParkingPrediction p1, ParkingPrediction p2) {

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date date1 = sdf.parse(p1.getDs());
            Date date2 = sdf.parse(p2.getDs());

            double timestamp1 = date1.getTime();
            double timestamp2 = date2.getTime();

            double diff1 = Math.abs(timestamp1 - currentTimestamp);
            double diff2 = Math.abs(timestamp2 - currentTimestamp);

            if (diff1 != diff2) {
                return Double.compare(diff2,diff1);
            }

            if (!p1.getDs().equals(p2.getDs())) {
                return p1.getDs().compareTo(p2.getDs());
            }

            return Double.compare(p2.getProbability(), p1.getProbability());

        } catch (Exception e) {

            return 0;
        }
    }
}
