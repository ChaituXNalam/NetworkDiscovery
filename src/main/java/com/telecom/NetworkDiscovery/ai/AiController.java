package com.telecom.NetworkDiscovery.ai;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "http://localhost:5173") // Allow access from React frontend
public class AiController {

    private final GroqService groqService;

    public AiController(GroqService groqService) {
        this.groqService = groqService;
    }

    @PostMapping("/ask")
    public ResponseEntity<String> askAi(@RequestBody AiRequest request) {
        // Validation: Ensure query is present
        if (request.getQuery() == null || request.getQuery().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Query cannot be empty.");
        }

        // Call Service
        // The 'context' is already a type-safe UserRole Enum thanks to the DTO
        String response = groqService.getAiResponse(request.getQuery(), request.getContext());
        
        return ResponseEntity.ok(response);
    }
}