package com.productivity.monitoring.service;

import com.productivity.monitoring.model.Session;
import com.productivity.monitoring.model.User;
import com.productivity.monitoring.repository.SessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessionService {
    
    private final SessionRepository sessionRepository;
    
    public SessionService(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }
    
    @Transactional
    public Session startSession(User user) {
        // End any active sessions
        sessionRepository.findByUserAndStatus(user, Session.SessionStatus.ACTIVE)
                .ifPresent(session -> {
                    session.setStatus(Session.SessionStatus.COMPLETED);
                    session.setEndTime(LocalDateTime.now());
                    if (session.getStartTime() != null) {
                        session.setDurationSeconds(
                                Duration.between(session.getStartTime(), session.getEndTime()).getSeconds()
                        );
                    }
                    sessionRepository.save(session);
                });
        
        Session session = new Session();
        session.setUser(user);
        session.setStartTime(LocalDateTime.now());
        session.setStatus(Session.SessionStatus.ACTIVE);
        return sessionRepository.save(session);
    }
    
    @Transactional
    public Session endSession(Long sessionId, User user) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        
        if (!session.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        session.setEndTime(LocalDateTime.now());
        session.setStatus(Session.SessionStatus.COMPLETED);
        if (session.getStartTime() != null) {
            session.setDurationSeconds(
                    Duration.between(session.getStartTime(), session.getEndTime()).getSeconds()
            );
        }
        return sessionRepository.save(session);
    }
    
    public List<Session> getUserSessions(User user) {
        return sessionRepository.findByUser(user);
    }
    
    public Session getActiveSession(User user) {
        return sessionRepository.findByUserAndStatus(user, Session.SessionStatus.ACTIVE)
                .orElse(null);
    }
    
    @Transactional
    public Session updateSessionMetrics(Long sessionId, Double averageAttentionScore, Integer totalDistractions) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        session.setAverageAttentionScore(averageAttentionScore);
        session.setTotalDistractions(totalDistractions);
        return sessionRepository.save(session);
    }
}

