package com.example.parking.controller.admin;

import com.example.parking.service.ParkingService;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController("adminParkingController")
@CrossOrigin
@RequestMapping("/admin/parking")
@Api(tags = "车位信息")
public class ParkingController {
    @Autowired
    private ParkingService parkingService;

    @PostMapping("/insertData")
    @ApiOperation("传入文件批量插入车库的车位信息")
    public Result<String> insertData(@RequestParam("file") MultipartFile file, @RequestParam("parkingLotId") Long parkingLotId) throws Exception {
        if (file.isEmpty()) {
            return Result.error("请选择文件上传！");
        }

        try {
            parkingService.insertData(file, parkingLotId);
            return Result.success();
        } catch (RuntimeException e) {

            return Result.error(e.getMessage());
        }
    }
}
