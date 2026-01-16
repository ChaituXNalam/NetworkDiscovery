package com.telecom.NetworkDiscovery.controller;

import com.telecom.NetworkDiscovery.entity.User;
import com.telecom.NetworkDiscovery.repository.UserRepository;
import com.telecom.NetworkDiscovery.security.JwtUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    public AuthController(UserRepository userRepository, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getPassword().equals(password)) {
            // Generate JWT Token
            String token = jwtUtils.generateToken(user.getUsername(), user.getRole().name());

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("token", token); // Send token to Frontend
            response.put("role", user.getRole().name());
            response.put("username", user.getUsername());
            return response;
        } else {
            throw new RuntimeException("Invalid credentials");
        }
    }
}