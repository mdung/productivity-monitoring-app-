package com.productivity.monitoring.controller;

import com.productivity.monitoring.model.Settings;
import com.productivity.monitoring.model.User;
import com.productivity.monitoring.repository.SettingsRepository;
import com.productivity.monitoring.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@CrossOrigin(origins = "*")
public class SettingsController {
    
    private final SettingsRepository settingsRepository;
    private final UserRepository userRepository;
    
    public SettingsController(SettingsRepository settingsRepository, UserRepository userRepository) {
        this.settingsRepository = settingsRepository;
        this.userRepository = userRepository;
    }
    
    @GetMapping
    public ResponseEntity<Settings> getSettings(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Settings settings = settingsRepository.findByUser(user)
                .orElseGet(() -> {
                    Settings newSettings = new Settings();
                    newSettings.setUser(user);
                    return settingsRepository.save(newSettings);
                });
        
        return ResponseEntity.ok(settings);
    }
    
    @PutMapping
    public ResponseEntity<Settings> updateSettings(@RequestBody Map<String, Object> settingsData, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Settings settings = settingsRepository.findByUser(user)
                .orElseGet(() -> {
                    Settings newSettings = new Settings();
                    newSettings.setUser(user);
                    return newSettings;
                });
        
        if (settingsData.containsKey("detectionSensitivity")) {
            settings.setDetectionSensitivity((Integer) settingsData.get("detectionSensitivity"));
        }
        if (settingsData.containsKey("alertThreshold")) {
            settings.setAlertThreshold((Integer) settingsData.get("alertThreshold"));
        }
        if (settingsData.containsKey("privacyMode")) {
            settings.setPrivacyMode((Boolean) settingsData.get("privacyMode"));
        }
        if (settingsData.containsKey("notificationsEnabled")) {
            settings.setNotificationsEnabled((Boolean) settingsData.get("notificationsEnabled"));
        }
        
        settings = settingsRepository.save(settings);
        return ResponseEntity.ok(settings);
    }
}

