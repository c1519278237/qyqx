package com.example.parking.controller.user;

import com.example.parking.pojo.dto.ParkingPredictionDTO;
import com.example.parking.pojo.entity.PageInfoHelper;
import com.example.parking.pojo.vo.ParkingPredictionVO;
import com.example.parking.service.ForecastService;
import com.example.parking.pojo.entity.Parking;
import com.example.parking.service.ParkingService;
import com.example.parking.utils.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@RestController("userForecastController")
@RequestMapping("/forecast")
@Api(tags = "预测")
@Slf4j
public class ForecastController {

    @Autowired
    private ForecastService forecastService;
    @Autowired
    private ParkingService parkingService;

    @GetMapping
    @ApiOperation("查找最近的1000条历史记录")
    public Result<List<Parking>> find(){
        List<Parking> parkingList = parkingService.findLatest1000();

        Collections.reverse(parkingList);

        parkingList.sort(Comparator.comparing(Parking::getTime));
        return Result.success(parkingList);
    }

    @GetMapping("/result/{parkinglotid}")
    @ApiOperation("获得特定车库预测的结果")
    public Result<List<ParkingPredictionVO>> getParkingPredictions(@PathVariable Long parkinglotid) {
        List<ParkingPredictionVO> predictions = forecastService.getParkingPredictions(parkinglotid);
        return Result.success(predictions);
    }

    @GetMapping("/result")
    @ApiOperation("按地点分页查询预测")
    public Result<PageInfo<ParkingPredictionVO>> getResultByLocation(String location, PageInfoHelper pageInfoHelper){
        if (!valid(pageInfoHelper, location)) return Result.error("请检查地点和分页参数");
        PageHelper.startPage(pageInfoHelper.getPage(),pageInfoHelper.getPageSize());
        List<ParkingPredictionVO> parkingPredictions = forecastService.getResult(location);
        PageInfo<ParkingPredictionVO> pageInfo = new PageInfo<>(parkingPredictions);
        return Result.success(pageInfo);
    }

    @GetMapping("/resultAndSort")
    @ApiOperation("按到达时刻或区间位置排序")
    public Result<PageInfo<ParkingPredictionVO>> getResultAndSort(ParkingPredictionDTO parkingPredictionDTO) {
        Integer sort = parkingPredictionDTO.getSortType();
        String arrival = parkingPredictionDTO.getArrivalTime();
        if (!valid(parkingPredictionDTO, parkingPredictionDTO.getLocation()) || arrival == null
                || sort == null || (sort != 1 && sort != 3)) {
            return Result.error("请检查地点、时间、排序和分页参数");
        }
        try {
            var format = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm[:ss]").withResolverStyle(ResolverStyle.STRICT);
            LocalDateTime date = LocalDateTime.parse(arrival, format);
            if (date.getYear() < 1000) return Result.error("无效到达时间");
            parkingPredictionDTO.setArrivalTime(date.format(DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss")));
        } catch (DateTimeParseException ex) {
            return Result.error("无效到达时间");
        }
        PageHelper.startPage(parkingPredictionDTO.getPage(), parkingPredictionDTO.getPageSize());

        List<ParkingPredictionVO> parkingPredictionVOList = forecastService.getResultAndSort(parkingPredictionDTO);
        PageInfo<ParkingPredictionVO> pageInfo = new PageInfo<>(parkingPredictionVOList);
        return Result.success(pageInfo);
    }

    private static boolean valid(PageInfoHelper page, String location) {
        return location != null && !location.isBlank() && page.getPage() != null && page.getPage() > 0
                && page.getPageSize() != null && page.getPageSize() > 0 && page.getPageSize() <= 100;
    }
}
