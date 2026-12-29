package com.example.parking.controller.admin;

import com.example.parking.pojo.entity.PageInfoHelper;
import com.example.parking.pojo.entity.ParkingLot;
import com.example.parking.pojo.vo.ParkingLotVO;
import com.example.parking.service.ParkingLotService;
import com.example.parking.utils.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("adminParkingLotController")
@Api(tags = "车库信息")
@RequestMapping("/admin/parking")
public class ParkingLotController {
    @Autowired
    private ParkingLotService parkingLotService;

    @GetMapping("/details")
    @ApiOperation("分页获取所有车库信息")
    public Result<PageInfo<ParkingLotVO>> getAllParkingLot(PageInfoHelper pageInfoHelper){
        PageHelper.startPage(pageInfoHelper.getPage(),pageInfoHelper.getPageSize());
        List<ParkingLotVO> parkingLotVOList = parkingLotService.findAll();
        PageInfo<ParkingLotVO> parkingLotPageInfo = new PageInfo<>(parkingLotVOList);
        return Result.success(parkingLotPageInfo);
    }

    @GetMapping("/nearby")
    @ApiOperation("根据经纬度获取附近的车库信息")
    public Result<List<ParkingLotVO>> getNearbyParkingLots(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam Integer page,
            @RequestParam Integer pageSize) {
        List<ParkingLotVO> parkingLotVOList = parkingLotService.findByDistance(latitude, longitude, page, pageSize);
        return Result.success(parkingLotVOList);
    }
}
