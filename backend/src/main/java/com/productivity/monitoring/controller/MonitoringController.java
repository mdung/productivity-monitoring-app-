package com.productivity.monitoring.controller;

import com.productivity.monitoring.dto.request.MonitoringDataRequest;
import com.productivity.monitoring.model.DistractionEvent;
import com.productivity.monitoring.model.Session;
import com.productivity.monitoring.model.User;
import com.productivity.monitoring.repository.SessionRepository;
import com.productivity.monitoring.repository.UserRepository;
import com.productivity.monitoring.service.DetectionService;
import com.productivity.monitoring.service.MonitoringService;
import com.productivity.monitoring.service.SessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring")
@CrossOrigin(origins = "*")
public class MonitoringController {
    
    private final MonitoringService monitoringService;
    private final DetectionService detectionService;
    private final SessionService sessionService;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final com.productivity.monitoring.service.NotificationService notificationService;
    
    public MonitoringController(MonitoringService monitoringService, DetectionService detectionService,
                               SessionService sessionService, SessionRepository sessionRepository,
                               UserRepository userRepository, SimpMessagingTemplate messagingTemplate,
                               com.productivity.monitoring.service.NotificationService notificationService) {
        this.monitoringService = monitoringService;
        this.detectionService = detectionService;
        this.sessionService = sessionService;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
        this.notificationService = notificationService;
    }
    
    @PostMapping("/data")
    public ResponseEntity<Map<String, Object>> processMonitoringData(
            @RequestBody MonitoringDataRequest request, Authentication authentication) {
        
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Session session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new RuntimeException("Session not found"));
        
        if (!session.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        // Calculate attention score
        Double attentionScore = detectionService.calculateAttentionScore(
                request.getFaceDetected(), request.getEyesDetected(), request.getHeadPose()
        );
        
        // Save monitoring data
        monitoringService.saveMonitoringData(
                session, attentionScore, request.getFaceDetected(),
                request.getEyesDetected(), request.getHeadPose(), request.getFrameData()
        );
        
        // Check for distraction
        boolean isDistracted = detectionService.isDistracted(
                request.getFaceDetected(), request.getEyesDetected(),
                request.getHeadPose(), attentionScore
        );
        
        if (isDistracted) {
            DistractionEvent.EventType eventType = detectionService.getDistractionType(
                    request.getFaceDetected(), request.getEyesDetected(), request.getHeadPose()
            );
            monitoringService.logDistractionEvent(session, eventType, 1L, DistractionEvent.Severity.MEDIUM);
            
            // Send notification
            notificationService.sendDistractionAlert(user, eventType.name());
        }
        
        // Send real-time update
        Map<String, Object> update = new HashMap<>();
        update.put("attentionScore", attentionScore);
        update.put("faceDetected", request.getFaceDetected());
        update.put("eyesDetected", request.getEyesDetected());
        update.put("timestamp", System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/monitoring/" + session.getId(), update);
        
        Map<String, Object> response = new HashMap<>();
        response.put("attentionScore", attentionScore);
        response.put("isDistracted", isDistracted);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/sessions/{sessionId}/finalize")
    public ResponseEntity<Map<String, Object>> finalizeSession(@PathVariable Long sessionId, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        
        if (!session.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        // Calculate final metrics
        Double avgAttention = monitoringService.calculateAverageAttentionScore(session);
        Long totalDistractions = monitoringService.getSessionDistractionEvents(session).stream().count();
        
        sessionService.updateSessionMetrics(sessionId, avgAttention, totalDistractions.intValue());
        
        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", sessionId);
        response.put("averageAttentionScore", avgAttention);
        response.put("totalDistractions", totalDistractions);
        return ResponseEntity.ok(response);
    }
}

