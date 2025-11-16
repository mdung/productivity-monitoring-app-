package com.productivity.monitoring.dto.response;

import com.productivity.monitoring.model.Session;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SessionResponse {
    private Long id;
    private Long userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long durationSeconds;
    private Double averageAttentionScore;
    private Integer totalDistractions;
    private Session.SessionStatus status;
    
    public static SessionResponse from(Session session) {
        SessionResponse response = new SessionResponse();
        response.setId(session.getId());
        response.setUserId(session.getUser().getId());
        response.setStartTime(session.getStartTime());
        response.setEndTime(session.getEndTime());
        response.setDurationSeconds(session.getDurationSeconds());
        response.setAverageAttentionScore(session.getAverageAttentionScore());
        response.setTotalDistractions(session.getTotalDistractions());
        response.setStatus(session.getStatus());
        return response;
    }
}

