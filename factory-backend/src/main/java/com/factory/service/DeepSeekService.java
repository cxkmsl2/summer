package com.factory.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DeepSeekService {

    @Value("${ai.deepseek.api-url}")
    private String apiUrl;

    @Value("${ai.deepseek.api-key}")
    private String apiKey;

    @Value("${ai.deepseek.model}")
    private String model;

    /**
     * Call DeepSeek API with a user prompt
     * @param prompt user message
     * @return AI response content
     */
    public String chat(String prompt) {
        if ("YOUR_DEEPSEEK_API_KEY_HERE".equals(apiKey)) {
            return "Please configure your DeepSeek API key in application.yml to use the AI Agent feature.";
        }

        try {
            JSONObject requestBody = new JSONObject();
            requestBody.set("model", model);
            
            JSONArray messages = new JSONArray();
            JSONObject userMessage = new JSONObject();
            userMessage.set("role", "user");
            userMessage.set("content", prompt);
            messages.add(userMessage);
            
            requestBody.set("messages", messages);

            String responseBody = HttpRequest.post(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(requestBody.toString())
                    .execute().body();

            JSONObject jsonResponse = JSONUtil.parseObj(responseBody);
            
            if (jsonResponse.containsKey("choices")) {
                return jsonResponse.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getStr("content");
            }
            
            return "Error from API: " + responseBody;
        } catch (Exception e) {
            return "Failed to connect to DeepSeek: " + e.getMessage();
        }
    }
}
