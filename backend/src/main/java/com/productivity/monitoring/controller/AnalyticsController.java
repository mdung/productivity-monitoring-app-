package com.productivity.monitoring.controller;

import com.productivity.monitoring.model.User;
import com.productivity.monitoring.repository.UserRepository;
import com.productivity.monitoring.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {
    
    private final AnalyticsService analyticsService;
    private final UserRepository userRepository;
    
    public AnalyticsController(AnalyticsService analyticsService, UserRepository userRepository) {
        this.analyticsService = analyticsService;
        this.userRepository = userRepository;
    }
    
    @GetMapping("/daily")
    public ResponseEntity<Map<String, Object>> getDailyStats(
            @RequestParam(required = false) String date, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDateTime targetDate = date != null ? LocalDateTime.parse(date) : LocalDateTime.now();
        Map<String, Object> stats = analyticsService.getDailyStats(user, targetDate);
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/weekly")
    public ResponseEntity<Map<String, Object>> getWeeklyStats(
            @RequestParam(required = false) String startDate, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : LocalDateTime.now().minusDays(7);
        Map<String, Object> stats = analyticsService.getWeeklyStats(user, start);
        return ResponseEntity.ok(stats);
    }
}

