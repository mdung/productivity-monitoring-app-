package com.productivity.monitoring.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "monitoring_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringData {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;
    
    @Column(nullable = false)
    private LocalDateTime timestamp;
    
    @Column(name = "attention_score")
    private Double attentionScore;
    
    @Column(name = "face_detected")
    private Boolean faceDetected;
    
    @Column(name = "eyes_detected")
    private Boolean eyesDetected;
    
    @Column(name = "head_pose")
    private String headPose; // JSON string or simple description
    
    @Column(name = "frame_data", columnDefinition = "TEXT")
    private String frameData; // JSON string with additional frame data
}

