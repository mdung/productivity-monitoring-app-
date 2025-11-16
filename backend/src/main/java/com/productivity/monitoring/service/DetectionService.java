package com.productivity.monitoring.service;

import com.productivity.monitoring.model.DistractionEvent;
import org.springframework.stereotype.Service;

@Service
public class DetectionService {
    
    /**
     * Calculate attention score based on detection data
     * This is a simplified version - in production, this would use ML models
     */
    public Double calculateAttentionScore(Boolean faceDetected, Boolean eyesDetected, String headPose) {
        if (faceDetected == null || !faceDetected) {
            return 0.0; // No face detected = no attention
        }
        
        double score = 50.0; // Base score if face is detected
        
        if (eyesDetected != null && eyesDetected) {
            score += 30.0; // Eyes detected adds to score
        }
        
        // Head pose analysis (simplified)
        if (headPose != null) {
            if (headPose.contains("forward") || headPose.contains("center")) {
                score += 20.0;
            } else if (headPose.contains("slight")) {
                score += 10.0;
            } else {
                score -= 20.0; // Looking away reduces score
            }
        }
        
        return Math.min(100.0, Math.max(0.0, score));
    }
    
    /**
     * Determine if current state indicates distraction
     */
    public boolean isDistracted(Boolean faceDetected, Boolean eyesDetected, String headPose, Double attentionScore) {
        if (attentionScore == null || attentionScore < 30) {
            return true;
        }
        if (faceDetected == null || !faceDetected) {
            return true;
        }
        if (headPose != null && (headPose.contains("away") || headPose.contains("left") || headPose.contains("right"))) {
            return true;
        }
        return false;
    }
    
    /**
     * Determine distraction event type
     */
    public DistractionEvent.EventType getDistractionType(Boolean faceDetected, Boolean eyesDetected, String headPose) {
        if (faceDetected == null || !faceDetected) {
            return DistractionEvent.EventType.NO_FACE;
        }
        if (eyesDetected != null && !eyesDetected) {
            return DistractionEvent.EventType.EYES_CLOSED;
        }
        if (headPose != null && (headPose.contains("away") || headPose.contains("left") || headPose.contains("right"))) {
            return DistractionEvent.EventType.LOOKING_AWAY;
        }
        return DistractionEvent.EventType.LOOKING_AWAY; // Default
    }
}

