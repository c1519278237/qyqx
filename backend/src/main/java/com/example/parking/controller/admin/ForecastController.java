package com.example.parking.controller.admin;

import com.example.parking.service.ForecastService;
import org.springframework.web.client.RestClientException;
import com.example.parking.utils.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController("adminForecastController")
@RequestMapping("/admin/forecast")
@Api(tags = "预测")
public class ForecastController {

    @Autowired
    private ForecastService forecastService;

    @PostMapping
    @ApiOperation("使用每库最近一千条历史预测")
    public Result<Void> forecastAllParkingLots() {
        return forecastAllParkingLotsWithN(1000);
    }

    @PostMapping("/all-with-n")
    @ApiOperation("使用每库最近 n 条历史预测")
    public Result<Void> forecastAllParkingLotsWithN(@RequestParam int n) {
        if (n < 2) return Result.error("至少需要两条历史记录");
        try {
            forecastService.forecastAllParkingLotsWithN(n);
            return Result.success();
        } catch (IllegalArgumentException | RestClientException ex) {
            return Result.error("请检查历史记录、预测服务与返回的时间序列，本批未写入");
        }
    }
}
