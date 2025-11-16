package com.productivity.monitoring.dto.request;

import lombok.Data;

@Data
public class MonitoringDataRequest {
    private Long sessionId;
    private Double attentionScore;
    private Boolean faceDetected;
    private Boolean eyesDetected;
    private String headPose;
    private String frameData;
}

