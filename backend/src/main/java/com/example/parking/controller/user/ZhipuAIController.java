package com.example.parking.controller.user;

import com.example.parking.pojo.vo.ZhipuAIResponse;
import com.example.parking.utils.ZhipuAIUtils;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/zhipuai")
@Api(tags = "智谱ai")
public class ZhipuAIController {

    @Autowired
    private ZhipuAIUtils zhipuAIUtils;

    @PostMapping("/generate")
    public ZhipuAIResponse generateText(@RequestBody Map<String, String> request) {
        String prompt = request.get("prompt");
        if (prompt == null || prompt.isEmpty()) {
            throw new IllegalArgumentException("Prompt parameter is missing or empty");
        }
        return zhipuAIUtils.callGlm4Api(prompt);
    }
}
