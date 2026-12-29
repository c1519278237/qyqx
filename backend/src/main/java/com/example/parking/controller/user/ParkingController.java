package com.example.parking.controller.user;

import com.example.parking.pojo.entity.Parking;
import com.example.parking.service.ParkingService;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/parking")
@Api(tags = "车位信息")
public class ParkingController {
    @Autowired
    private ParkingService parkingService;

    @GetMapping("/findAll")
    @ApiOperation("获得所有时间的车库车位数据")
    public Result<List<Parking>> query(){
        List<Parking> parkingList = parkingService.findAll();
        return Result.success(parkingList);
    }

    @GetMapping("/findLatest1000")
    @ApiOperation("获得最新1000条时间的车库车位数据")
    public Result<List<Parking>> findLatest1000(){
        List<Parking> latest1000 = parkingService.findLatest1000();
        return Result.success(latest1000);
    }

    @GetMapping("/getDetails/{parkingLotId}")
    @ApiOperation("获得指定车库的指定时间后车位信息")
    public Result<List<Parking>> getDetailsByParkingLotId(@PathVariable Long parkingLotId,
                                                          @RequestParam(required = false)
                                                          @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")LocalDateTime time){
        List<Parking> parkingList = parkingService.getDetailsByParkingLotId(parkingLotId,time);
        return Result.success(parkingList);
    }

}
