package com.codereview.javareview.controller.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GeminiService {

    @Value("${openrouter.api.key}")
    private String API_KEY;

    public String getAPI_KEY() {
        return API_KEY;
    }


    public String getJavaCodeReviewResult(String code) throws Exception {

        ObjectMapper mapper = new ObjectMapper();

        String prompt = """
                You are a senior software engineer. Review the following Java code and respond in this format:
                
                1. 🔴 Bugs (if any)
                2. 🟡 Improvements
                3. 🟢 Best Practices
                
                Code:
                """ + code;

        Map<String, Object> requestBodyMap = Map.of(
                "model", "openai/gpt-3.5-turbo",
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                )
        );

        String requestBody = mapper.writeValueAsString(requestBodyMap);
        HttpRequest request= HttpRequest.newBuilder().
                uri(URI.create("https://openrouter.ai/api/v1/chat/completions"))
                .header("Authorization", "Bearer " + getAPI_KEY())
                .header("Content-Type", "application/json").
                 POST(HttpRequest.BodyPublishers.ofString(requestBody)).
                build();
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request,HttpResponse.BodyHandlers.ofString());
        System.out.println(response.body());
        JsonNode root = mapper.readTree(response.body());

        // Handle API error first
        if (root.has("error")) {
            throw new RuntimeException("API Error: " + root.get("error").toString());
        }

// Parse OpenAI/OpenRouter response
        JsonNode choices = root.get("choices");

        if (choices == null || !choices.isArray() || choices.size() == 0) {
            throw new RuntimeException("Invalid API response: 'choices' is empty");
        }

        JsonNode message = choices.get(0).path("message");
        String result = message.path("content").asText();

        return result;
    }
}
