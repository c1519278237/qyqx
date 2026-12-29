package com.example.parking.controller.admin;

import com.example.parking.pojo.entity.Parking;
import com.example.parking.pojo.entity.ParkingLot;
import com.example.parking.pojo.entity.ParkingPrediction;
import com.example.parking.pojo.vo.ParkingLotVO;
import com.example.parking.service.ForecastService;
import com.example.parking.service.ParkingLotService;
import com.example.parking.service.ParkingService;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.util.List;

@RestController("adminForecastController")
@RequestMapping("/admin/forecast")
@Api(tags = "预测")
public class ForecastController {

    @Autowired
    private ForecastService forecastService;
    @Autowired
    private ParkingService parkingService;
    @Autowired
    private ParkingLotService parkingLotService;

    @PostMapping
    @ApiOperation("预测未来车位情况并存入数据库")

    public Result forecastAllParkingLots() {
        List<ParkingLotVO> parkingLotVOS = parkingLotService.findAll();

        for (ParkingLotVO parkingLot : parkingLotVOS) {
            List<Parking> parkingList = parkingService.findLatest1000ByParkingLotId(parkingLot.getId());
            File csvFile = forecastService.createCSVFile(parkingList);
            byte[] result = forecastService.sendCSVToAPI(csvFile);
            List<ParkingPrediction> predictionList = forecastService.parseResponse(result);

            for (ParkingPrediction prediction : predictionList) {
                double y = prediction.getYhat();
                double lower = prediction.getYhatLower();
                double upper = prediction.getYhatUpper();
                double probability = (y - lower) / (upper - lower);
                prediction.setProbability(probability);
                prediction.setParkingLotId(parkingLot.getId());
            }
            forecastService.saveToDB(predictionList);
        }
        return Result.success();
    }

    @PostMapping("/all-with-n")
    @ApiOperation("根据所有车库的最新n条数据预测未来车位情况并存入数据库")
    public Result forecastAllParkingLotsWithN(@RequestParam int n) {
        forecastService.forecastAllParkingLotsWithN(n);
        return Result.success();
    }

}
