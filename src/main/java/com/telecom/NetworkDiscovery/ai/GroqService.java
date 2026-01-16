package com.telecom.NetworkDiscovery.ai;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.telecom.NetworkDiscovery.enums.UserRole;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.model}")
    private String model;

    @Value("${groq.url}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    private final PromptBuilder promptBuilder; // Inject PromptBuilder

    public GroqService(PromptBuilder promptBuilder) {
        this.restTemplate = new RestTemplate();
        this.promptBuilder = promptBuilder;
    }

    /**
     * Sends a prompt to the Groq AI API.
     * @param userQuery The raw question from the user.
     * @param context The UserRole enum (ADMIN, TECHNICIAN, etc.) to determine the AI persona.
     * @return The AI's text response.
     */
    public String getAiResponse(String userQuery, UserRole context) {
        // 1. Prepare Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        // 2. Build Messages (Persona + User Query)
        // Uses the PromptBuilder logic we defined previously
        List<Map<String, String>> messages = promptBuilder.buildMessages(userQuery, context);

        // 3. Construct Request Body
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("temperature", 0.7); // Adjust for creativity vs precision
        body.put("max_tokens", 800);  // Limit response length

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            // 4. Send Request to Groq
            ResponseEntity<Map> response = restTemplate.postForEntity(apiUrl, entity, Map.class);

            // 5. Parse Response (Standard OpenAI-compatible JSON structure)
            Map<String, Object> responseBody = response.getBody();
            if (responseBody == null || !responseBody.containsKey("choices")) {
                return "Error: Empty response received from AI provider.";
            }

            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
            if (choices.isEmpty()) {
                return "No response generated.";
            }

            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");

        } catch (Exception e) {
            e.printStackTrace(); // Good for server logs
            return "AI Service Unavailable: " + e.getMessage();
        }
    }
}