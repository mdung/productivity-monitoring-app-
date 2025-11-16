package com.productivity.monitoring.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "distraction_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DistractionEvent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private EventType eventType;
    
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    @Column(name = "duration_seconds")
    private Long durationSeconds;
    
    @Enumerated(EnumType.STRING)
    private Severity severity = Severity.MEDIUM;
    
    public enum EventType {
        LOOKING_AWAY, EYES_CLOSED, MULTIPLE_FACES, NO_FACE
    }
    
    public enum Severity {
        LOW, MEDIUM, HIGH
    }
}

