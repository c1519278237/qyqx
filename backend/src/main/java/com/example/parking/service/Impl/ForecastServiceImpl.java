package com.example.parking.service.Impl;

import com.example.parking.mapper.*;
import com.example.parking.pojo.dto.ParkingPredictionDTO;
import com.example.parking.pojo.entity.*;
import com.example.parking.pojo.vo.ParkingPredictionVO;
import com.example.parking.service.ForecastService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestTemplate;
import com.github.pagehelper.Page;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ForecastServiceImpl implements ForecastService {
    @Autowired
    private ParkingMapper parkingMapper;

    @Autowired
    private ForecastMapper forecastMapper;

    @Autowired
    private ParkingLotMapper parkingLotMapper;

    @Value("${api.url}")
    private String apiUrl;

    @Autowired
    private TransactionTemplate transactions;
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss")
            .withResolverStyle(java.time.format.ResolverStyle.STRICT);
    private final RestTemplate client = client();

    private static RestTemplate client() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(120000);
        return new RestTemplate(factory);
    }

    static ByteArrayResource history(List<Parking> rows) {
        var csv = new StringBuilder();
        for (Parking row : rows) {
            csv.append(row.getFormattedTime()).append(',').append(row.getCapacity()).append('\n');
        }
        return new ByteArrayResource(csv.toString().getBytes(StandardCharsets.UTF_8)) {
            @Override public String getFilename() { return "history.csv"; }
        };
    }

    private static double number(String text) {
        double v = Double.parseDouble(text);
        if (!Double.isFinite(v)) throw new IllegalArgumentException("Non-finite forecast");
        return v;
    }

    static List<ParkingPrediction> parseResponse(byte[] body, Long lot, LocalDateTime last) {
        if (body == null) throw new IllegalArgumentException("Missing forecast");
        String[] lines = new String(body, StandardCharsets.UTF_8).split("\\R");
        if (lines.length != 721 || !lines[0].equals("ds\tyhat\tyhat_lower\tyhat_upper")) {
            throw new IllegalArgumentException("Expected 720 hourly predictions");
        }
        var predictions = new ArrayList<ParkingPrediction>();
        for (int i = 1; i < lines.length; i++) {
            String[] fields = lines[i].split("\t", -1);
            if (fields.length != 4 || !last.plusHours(i).format(TIMESTAMP).equals(fields[0])) {
                throw new IllegalArgumentException("Unexpected forecast timestamp or columns");
            }
            double y = number(fields[1]), lower = number(fields[2]), upper = number(fields[3]);
            double width = upper - lower;
            if (width < 0 || !Double.isFinite(width) || Math.floor(y) < Integer.MIN_VALUE
                    || Math.floor(y) > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("Invalid forecast range");
            }
            Double position = width == 0 ? null : (y - lower) / width;
            if (position != null && !Double.isFinite(position)) {
                throw new IllegalArgumentException("Invalid interval position");
            }
            predictions.add(new ParkingPrediction(null, fields[0], y, lower, upper, position, lot));
        }
        return predictions;
    }

    public void forecastAllParkingLotsWithN(int n) {
        if (n < 2) throw new IllegalArgumentException("Insufficient history");
        var batch = new ArrayList<ParkingPrediction>();
        for (Long lot : parkingMapper.findAllParkingLotIds()) {
            List<Parking> rows = parkingMapper.findLatestNByParkingLotId(lot, n);
            if (rows.size() < 2) throw new IllegalArgumentException("Insufficient history");
            var request = new LinkedMultiValueMap<String, Object>();
            request.add("file", history(rows));
            byte[] response = client.postForObject(apiUrl, request, byte[].class);
            LocalDateTime last = rows.get(0).getTime().toInstant().atZone(ZoneId.systemDefault())
                    .toLocalDateTime().truncatedTo(ChronoUnit.MINUTES);
            batch.addAll(parseResponse(response, lot, last));
        }
        if (batch.isEmpty()) throw new IllegalArgumentException("Missing history");
        // No database transaction is held while waiting for Flask.
        transactions.executeWithoutResult(status -> batch.forEach(forecastMapper::upsert));
    }

    public List<ParkingPredictionVO> getParkingPredictions(Long id) {
        return views(forecastMapper.getPredictions(id));
    }

    public List<ParkingPredictionVO> getResult(String location) {
        return views(forecastMapper.getProbabilityResult(location));
    }

    public List<ParkingPredictionVO> getResultAndSort(ParkingPredictionDTO query) {
        return views(forecastMapper.getResultByLocationAndArrivalTime(query));
    }

    private List<ParkingPredictionVO> views(List<ParkingPrediction> rows) {
        List<ParkingPredictionVO> result = new ArrayList<>();
        if (rows instanceof Page<?>) {
            var page = (Page<?>) rows;
            var mapped = new Page<ParkingPredictionVO>(page.getPageNum(), page.getPageSize());
            mapped.setTotal(page.getTotal());
            result = mapped;
        }
        var lots = new HashMap<Long, ParkingLot>();
        for (ParkingPrediction row : rows) {
            var view = new ParkingPredictionVO();
            BeanUtils.copyProperties(row, view);
            view.setYhat((int) Math.floor(row.getYhat()));
            if (row.getProbability() != null) {
                view.setProbability(BigDecimal.valueOf(row.getProbability()).setScale(3, RoundingMode.HALF_UP).doubleValue());
            }
            view.setParkingLot(lots.computeIfAbsent(row.getParkingLotId(), parkingLotMapper::find));
            result.add(view);
        }
        return result;
    }
}
