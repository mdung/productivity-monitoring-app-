package com.productivity.monitoring.controller;

import com.productivity.monitoring.dto.response.SessionResponse;
import com.productivity.monitoring.model.Session;
import com.productivity.monitoring.model.User;
import com.productivity.monitoring.repository.UserRepository;
import com.productivity.monitoring.service.SessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "*")
public class SessionController {
    
    private final SessionService sessionService;
    private final UserRepository userRepository;
    
    public SessionController(SessionService sessionService, UserRepository userRepository) {
        this.sessionService = sessionService;
        this.userRepository = userRepository;
    }
    
    @PostMapping("/start")
    public ResponseEntity<SessionResponse> startSession(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Session session = sessionService.startSession(user);
        return ResponseEntity.ok(SessionResponse.from(session));
    }
    
    @PostMapping("/{id}/end")
    public ResponseEntity<SessionResponse> endSession(@PathVariable Long id, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Session session = sessionService.endSession(id, user);
        return ResponseEntity.ok(SessionResponse.from(session));
    }
    
    @GetMapping
    public ResponseEntity<List<SessionResponse>> getUserSessions(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Session> sessions = sessionService.getUserSessions(user);
        List<SessionResponse> responses = sessions.stream()
                .map(SessionResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping("/active")
    public ResponseEntity<SessionResponse> getActiveSession(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Session session = sessionService.getActiveSession(user);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(SessionResponse.from(session));
    }
}

