package com.example.parking.controller.user;

import com.example.parking.pojo.entity.ParkingLot;
import com.example.parking.service.ParkingLotService;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@Api(tags = "车库信息")
@RequestMapping("/parking")
public class ParkingLotController {

    @Autowired
    private ParkingLotService parkingLotService;

    @GetMapping("/details/{id}")
    @ApiOperation("查询车库信息")
    public Result<ParkingLot> getParkingLot(@PathVariable Long id) {
        ParkingLot parkingLot = parkingLotService.find(id);
        return Result.success(parkingLot);
    }

}
