package com.factory.controller;

import com.factory.service.DeepSeekService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin
public class DeepSeekController {

    @Autowired
    private DeepSeekService deepSeekService;

    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody Map<String, String> request) {
        String prompt = request.get("prompt");
        String response = deepSeekService.chat(prompt);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", response);
        result.put("msg", "success");
        return result;
    }
}
