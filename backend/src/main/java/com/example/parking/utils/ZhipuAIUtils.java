package com.example.parking.utils;

import com.example.parking.pojo.vo.ZhipuAIResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ZhipuAIUtils {

    @Value("${glm4.endpoint}")
    private String API_URL;

    @Value("${glm4.api-key}")
    private String API_KEY;

    public ZhipuAIResponse callGlm4Api(String prompt) {
        RestTemplate restTemplate = new RestTemplate();


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", API_KEY);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "glm-4-flash");
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        messages.add(message);
        requestBody.put("messages", messages);

        ObjectMapper objectMapper = new ObjectMapper();
        String jsonRequestBody;
        try {
            jsonRequestBody = objectMapper.writeValueAsString(requestBody);
        } catch (JsonProcessingException e) {

            ZhipuAIResponse errorResponse = new ZhipuAIResponse();
            errorResponse.setId("Error");
            errorResponse.setRequestId("Error");
            errorResponse.setModel("Error");
            return errorResponse;
        }

        HttpEntity<String> entity = new HttpEntity<>(jsonRequestBody, headers);

        try {

            ResponseEntity<String> response = restTemplate.postForEntity(API_URL, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {

                return objectMapper.readValue(response.getBody(), ZhipuAIResponse.class);
            } else {

                ZhipuAIResponse errorResponse = new ZhipuAIResponse();
                errorResponse.setId("Error");
                errorResponse.setRequestId("Error");
                errorResponse.setModel("Error");
                return errorResponse;
            }
        } catch (Exception e) {

            ZhipuAIResponse errorResponse = new ZhipuAIResponse();
            errorResponse.setId("Error");
            errorResponse.setRequestId("Error");
            errorResponse.setModel("Error");
            return errorResponse;
        }
    }
}
