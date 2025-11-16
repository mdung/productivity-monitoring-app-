package com.productivity.monitoring.service;

import com.productivity.monitoring.model.DistractionEvent;
import com.productivity.monitoring.model.MonitoringData;
import com.productivity.monitoring.model.Session;
import com.productivity.monitoring.model.User;
import com.productivity.monitoring.repository.DistractionEventRepository;
import com.productivity.monitoring.repository.MonitoringDataRepository;
import com.productivity.monitoring.repository.SessionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {
    
    private final SessionRepository sessionRepository;
    private final MonitoringDataRepository monitoringDataRepository;
    private final DistractionEventRepository distractionEventRepository;
    
    public AnalyticsService(SessionRepository sessionRepository,
                               MonitoringDataRepository monitoringDataRepository,
                               DistractionEventRepository distractionEventRepository) {
        this.sessionRepository = sessionRepository;
        this.monitoringDataRepository = monitoringDataRepository;
        this.distractionEventRepository = distractionEventRepository;
    }
    
    public Map<String, Object> getDailyStats(User user, LocalDateTime date) {
        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        
        List<Session> sessions = sessionRepository.findByUserAndStartTimeBetween(user, startOfDay, endOfDay);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSessions", sessions.size());
        stats.put("totalDuration", sessions.stream()
                .filter(s -> s.getDurationSeconds() != null)
                .mapToLong(Session::getDurationSeconds)
                .sum());
        stats.put("averageAttentionScore", sessions.stream()
                .filter(s -> s.getAverageAttentionScore() != null)
                .mapToDouble(Session::getAverageAttentionScore)
                .average()
                .orElse(0.0));
        stats.put("totalDistractions", sessions.stream()
                .filter(s -> s.getTotalDistractions() != null)
                .mapToInt(Session::getTotalDistractions)
                .sum());
        
        return stats;
    }
    
    public Map<String, Object> getWeeklyStats(User user, LocalDateTime startDate) {
        LocalDateTime endDate = startDate.plusDays(7);
        List<Session> sessions = sessionRepository.findByUserAndStartTimeBetween(user, startDate, endDate);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSessions", sessions.size());
        stats.put("totalDuration", sessions.stream()
                .filter(s -> s.getDurationSeconds() != null)
                .mapToLong(Session::getDurationSeconds)
                .sum());
        stats.put("averageAttentionScore", sessions.stream()
                .filter(s -> s.getAverageAttentionScore() != null)
                .mapToDouble(Session::getAverageAttentionScore)
                .average()
                .orElse(0.0));
        
        // Distraction breakdown by type
        Map<String, Long> distractionBreakdown = new HashMap<>();
        for (Session session : sessions) {
            List<DistractionEvent> events = distractionEventRepository.findBySession(session);
            for (DistractionEvent event : events) {
                String type = event.getEventType().name();
                distractionBreakdown.put(type, distractionBreakdown.getOrDefault(type, 0L) + 1);
            }
        }
        stats.put("distractionBreakdown", distractionBreakdown);
        
        return stats;
    }
    
    public List<MonitoringData> getAttentionTrend(Session session) {
        return monitoringDataRepository.findBySession(session);
    }
}

