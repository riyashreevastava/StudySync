package com.studysync.controller;

import com.studysync.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "StudySync Backend Service");
        health.put("environment", "development");
        
        return ResponseEntity.ok(ApiResponse.success("Service is healthy and running", health));
    }

    @GetMapping("/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> appInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "StudySync");
        info.put("tagline", "Plan • Focus • Track • Achieve");
        info.put("version", "0.0.1-SNAPSHOT");
        info.put("framework", "Spring Boot 3.3.4");

        return ResponseEntity.ok(ApiResponse.success("StudySync platform info", info));
    }
}
