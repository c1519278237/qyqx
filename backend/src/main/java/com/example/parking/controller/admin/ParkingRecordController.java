package com.example.parking.controller.admin;

import com.example.parking.pojo.dto.ParkingRecordByConditionDTO;
import com.example.parking.pojo.dto.ParkingRecordDTO;
import com.example.parking.pojo.entity.PageInfoHelper;
import com.example.parking.pojo.entity.ParkingRecords;
import com.example.parking.service.ParkingRecordsService;
import com.example.parking.utils.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminParkingRecordController")
@Api(tags = "车辆管理")
@RequestMapping("/admin/parkingRecords")
public class ParkingRecordController {
    @Autowired
    private ParkingRecordsService parkingRecordsService;

    @GetMapping("/list")
    @ApiOperation("查询指定车库所有车辆")
    public Result<PageInfo<ParkingRecords>> list(ParkingRecordDTO parkingRecordDTO) {
        PageHelper.startPage(parkingRecordDTO.getPage(), parkingRecordDTO.getPageSize());
        List<ParkingRecords> parkingRecords = parkingRecordsService.list(parkingRecordDTO);
        return Result.success(new PageInfo<>(parkingRecords));
    }

    @GetMapping("/listAll")
    @ApiOperation("查询所有车辆")
    public Result<PageInfo<ParkingRecords>> listAll(PageInfoHelper pageInfoHelper) {
        PageHelper.startPage(pageInfoHelper.getPage(), pageInfoHelper.getPageSize());
        List<ParkingRecords> parkingRecords = parkingRecordsService.listAll();
        return Result.success(new PageInfo<>(parkingRecords));
    }

    @GetMapping("/listByCondition")
    @ApiOperation("根据条件来查询车辆信息")
    public Result<PageInfo<ParkingRecords>> listByCondition(ParkingRecordByConditionDTO parkingRecordByConditionDTO) {
        PageHelper.startPage(parkingRecordByConditionDTO.getPage(),parkingRecordByConditionDTO.getPageSize());
        List<ParkingRecords> parkingRecordsList = parkingRecordsService.listByCondition(parkingRecordByConditionDTO);
        return Result.success(new PageInfo<>(parkingRecordsList));
    }

    @PutMapping("/update")
    @ApiOperation("根据条件修改指定id车辆信息")
    public Result updateByCondition(@RequestBody ParkingRecords parkingRecords){
        parkingRecordsService.updateByCondition(parkingRecords);
        return Result.success();
    }

}
