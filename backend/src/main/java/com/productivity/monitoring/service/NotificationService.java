package com.productivity.monitoring.service;

import com.productivity.monitoring.model.Settings;
import com.productivity.monitoring.model.User;
import com.productivity.monitoring.repository.SettingsRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationService {
    
    private final SimpMessagingTemplate messagingTemplate;
    private final SettingsRepository settingsRepository;
    
    public NotificationService(SimpMessagingTemplate messagingTemplate, SettingsRepository settingsRepository) {
        this.messagingTemplate = messagingTemplate;
        this.settingsRepository = settingsRepository;
    }
    
    public void sendDistractionAlert(User user, String eventType) {
        Settings settings = settingsRepository.findByUser(user).orElse(null);
        if (settings != null && !settings.getNotificationsEnabled()) {
            return; // Notifications disabled
        }
        
        Map<String, Object> alert = new HashMap<>();
        alert.put("type", "distraction");
        alert.put("eventType", eventType);
        alert.put("timestamp", System.currentTimeMillis());
        alert.put("message", "You appear to be distracted. Please refocus on your work.");
        
        messagingTemplate.convertAndSend("/topic/alerts/" + user.getId(), alert);
    }
    
    public void sendDailySummary(User user, Map<String, Object> summary) {
        Settings settings = settingsRepository.findByUser(user).orElse(null);
        if (settings != null && !settings.getNotificationsEnabled()) {
            return;
        }
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "daily_summary");
        notification.put("timestamp", System.currentTimeMillis());
        notification.put("data", summary);
        
        messagingTemplate.convertAndSend("/topic/notifications/" + user.getId(), notification);
    }
}

