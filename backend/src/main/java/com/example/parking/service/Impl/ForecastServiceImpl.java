package com.example.parking.service.Impl;

import com.example.parking.constant.StrategyConstant;
import com.example.parking.mapper.ParkingLotMapper;
import com.example.parking.pojo.dto.ParkingPredictionDTO;
import com.example.parking.pojo.entity.ParkingLot;
import com.example.parking.pojo.vo.ParkingPredictionVO;
import com.example.parking.service.ForecastService;
import com.example.parking.pojo.entity.Parking;
import com.example.parking.pojo.entity.ParkingPrediction;
import com.example.parking.mapper.ForecastMapper;
import com.example.parking.mapper.ParkingMapper;
import com.example.parking.utils.ParkingPredictionComparator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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

    @Value("${parking.csv-directory:.}")
    private String csvDirectory;

    private RestTemplate restTemplate = new RestTemplate();

    public List<Parking> getAllParkingData() {
        return parkingMapper.find();
    }

    public File createCSVFile(List<Parking> parkingList)  {

        File csvFile = new File(csvDirectory, "data.csv");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile))) {

            for (Parking parking : parkingList) {
                Date ds = parking.getTime();
                int dy = parking.getCapacity();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm");
                String formattedTime = sdf.format(ds);
                writer.write(formattedTime + "," + dy);
                writer.newLine();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return csvFile;
    }

    public byte[] sendCSVToAPI(File csvFile)  {

        restTemplate.getMessageConverters().add(new ByteArrayHttpMessageConverter());
        restTemplate.getMessageConverters().add(new FormHttpMessageConverter());
        restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
        restTemplate.getMessageConverters().add(new StringHttpMessageConverter());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        FileSystemResource resource = new FileSystemResource(csvFile);
        MultiValueMap<String, Object> request = new LinkedMultiValueMap<>();
        request.add("file", resource);
        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(request, headers);
        ResponseEntity<byte[]> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, byte[].class);
        return response.getBody();
    }

    public List<ParkingPrediction> parseResponse(byte[] result)  {

        List<ParkingPrediction> predictionList = new ArrayList<>();
        String[] lines = new String(result, StandardCharsets.UTF_8).split("\n");
        boolean firstLine = true;
        for (String line : lines) {
            if (firstLine) {
                firstLine = false;
                continue;
            }
            String[] fields = line.split("\t");
            if (fields.length == 4) {
                ParkingPrediction prediction = new ParkingPrediction();
                prediction.setDs(fields[0]);
                prediction.setYhat(Double.parseDouble(fields[1]));
                prediction.setYhatLower(Double.parseDouble(fields[2]));
                prediction.setYhatUpper(Double.parseDouble(fields[3]));
                predictionList.add(prediction);
            }
        }
        return predictionList;
    }

    public void saveToDB(List<ParkingPrediction> predictionList) {

        for (ParkingPrediction prediction : predictionList) {
            forecastMapper.insert(prediction);
        }
    }

    public File saveResponseToFile(byte[] result)  {

        File outputFile = new File(csvDirectory, "output.csv");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            String[] lines = new String(result, StandardCharsets.UTF_8).split("\n");
            for (String line : lines) {
                String[] fields = line.split("\t");
                if (fields.length == 4) {
                    writer.write(String.join(",", fields) + "\n");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return outputFile;
    }

    public Resource createResource(File file) {

        return new FileSystemResource(file);
    }

    public List<ParkingPrediction> getAllParkingPredictions() {
        return forecastMapper.getAllPredictions();
    }

    public List<ParkingPredictionVO> getParkingPredictions(Long parkinglotid) {
        List<ParkingPrediction> parkingPredictionList = forecastMapper.getPredictions(parkinglotid);
        List<ParkingPredictionVO> parkingPredictionVOS = newBeanUtils(parkingPredictionList);
        return parkingPredictionVOS;
    }

    public List<ParkingPredictionVO> getResult(String location) {

        List<ParkingPrediction> parkingPredictionList = forecastMapper.getProbabilityResult(location);
        List<ParkingPredictionVO> parkingPredictionVOS = newBeanUtils(parkingPredictionList);

        return parkingPredictionVOS;
    }

    @Override
    public List<ParkingPrediction> getResultByLocationAndArrivalTime(String location, String arrivalTime) {

        return forecastMapper.getResultByLocationAndArrivalTime(location, arrivalTime);
    }

    @Override
    public List<ParkingPredictionVO> getResultAndSort(ParkingPredictionDTO parkingPredictionDTO) {
        String location = parkingPredictionDTO.getLocation();
        String arrivalTime = parkingPredictionDTO.getArrivalTime();
        Integer sortType = parkingPredictionDTO.getSortType();

        List<ParkingPrediction> parkingPredictions = forecastMapper.getResultByLocationAndArrivalTime(location, arrivalTime);

        long currentTimestamp = System.currentTimeMillis();

        if (StrategyConstant.TIME_PRIORITY == sortType) {

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            parkingPredictions.sort((p1, p2) -> {
                try {
                    Date ds1 = sdf.parse(p1.getDs());
                    Date ds2 = sdf.parse(p2.getDs());
                    long diff1 = Math.abs(ds1.getTime() - currentTimestamp);
                    long diff2 = Math.abs(ds2.getTime() - currentTimestamp);
                    return Long.compare(diff1, diff2);
                } catch (ParseException e) {

                    return 0;
                }
            });
        }

        else if (StrategyConstant.PROBABILITY_PRIORITY == sortType) {

            parkingPredictions.sort((p1, p2) -> Double.compare(p2.getProbability(), p1.getProbability()));
        }

        else if (StrategyConstant.DISTANCE_PRIORITY == sortType) {

        }

        else if (StrategyConstant.QUICK_PARKING == sortType) {

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            parkingPredictions.sort((p1, p2) -> {
                try {

                    Date ds1 = sdf.parse(p1.getDs());
                    Date ds2 = sdf.parse(p2.getDs());
                    long diff1 = Math.abs(ds1.getTime() - currentTimestamp);
                    long diff2 = Math.abs(ds2.getTime() - currentTimestamp);

                    double prob1 = p1.getProbability();
                    double prob2 = p2.getProbability();

                    double distance1 = 0.0;
                    double distance2 = 0.0;

                    double score1 = 0.7 * diff1 + 0.2 * (1 - prob1) + 0.1 * distance1;
                    double score2 = 0.7 * diff2 + 0.2 * (1 - prob2) + 0.1 * distance2;

                    return Double.compare(score1, score2);
                } catch (ParseException e) {

                    return 0;
                }
            });
        }

        List<ParkingPredictionVO> parkingPredictionVOList = newBeanUtils(parkingPredictions);
        return parkingPredictionVOList;
    }

    private List<ParkingPredictionVO> newBeanUtils(List<ParkingPrediction> parkingPredictionList){
        List<ParkingPredictionVO> parkingPredictionVOS = new ArrayList<>();

        for (ParkingPrediction prediction : parkingPredictionList) {
            ParkingPredictionVO predictionVO = new ParkingPredictionVO();
            BeanUtils.copyProperties(prediction, predictionVO);

            predictionVO.setYhat((int) Math.floor(prediction.getYhat()));

            BigDecimal probability = new BigDecimal(prediction.getProbability()).setScale(3, RoundingMode.HALF_UP);
            predictionVO.setProbability(probability.doubleValue());

            ParkingLot parkingLot = parkingLotMapper.find(prediction.getParkingLotId());
            predictionVO.setParkingLot(parkingLot);

            parkingPredictionVOS.add(predictionVO);
        }
        return parkingPredictionVOS;
    }

    public void forecastAllParkingLotsWithN(int n) {
        List<Long> parkingLotIds = parkingMapper.findAllParkingLotIds();
        for (Long parkingLotId : parkingLotIds) {
            List<Parking> parkingList = parkingMapper.findLatestNByParkingLotId(parkingLotId, n);
            if (parkingList.isEmpty()) {
                continue;
            }

            File csvFile = createCSVFile(parkingList);
            byte[] result = sendCSVToAPI(csvFile);
            List<ParkingPrediction> predictionList = parseResponse(result);

            for (ParkingPrediction prediction : predictionList) {
                double y = prediction.getYhat();
                double lower = prediction.getYhatLower();
                double upper = prediction.getYhatUpper();
                double probability = (y - lower) / (upper - lower);
                prediction.setProbability(probability);
                prediction.setParkingLotId(parkingLotId);
            }
            saveToDB(predictionList);
        }
    }
}
