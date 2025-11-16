package com.productivity.monitoring.service;

import com.productivity.monitoring.model.DistractionEvent;
import com.productivity.monitoring.model.MonitoringData;
import com.productivity.monitoring.model.Session;
import com.productivity.monitoring.repository.DistractionEventRepository;
import com.productivity.monitoring.repository.MonitoringDataRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MonitoringService {
    
    private final MonitoringDataRepository monitoringDataRepository;
    private final DistractionEventRepository distractionEventRepository;
    
    public MonitoringService(MonitoringDataRepository monitoringDataRepository,
                            DistractionEventRepository distractionEventRepository) {
        this.monitoringDataRepository = monitoringDataRepository;
        this.distractionEventRepository = distractionEventRepository;
    }
    
    @Transactional
    public MonitoringData saveMonitoringData(Session session, Double attentionScore, 
                                             Boolean faceDetected, Boolean eyesDetected,
                                             String headPose, String frameData) {
        MonitoringData data = new MonitoringData();
        data.setSession(session);
        data.setTimestamp(LocalDateTime.now());
        data.setAttentionScore(attentionScore);
        data.setFaceDetected(faceDetected);
        data.setEyesDetected(eyesDetected);
        data.setHeadPose(headPose);
        data.setFrameData(frameData);
        return monitoringDataRepository.save(data);
    }
    
    @Transactional
    public DistractionEvent logDistractionEvent(Session session, DistractionEvent.EventType eventType,
                                                Long durationSeconds, DistractionEvent.Severity severity) {
        DistractionEvent event = new DistractionEvent();
        event.setSession(session);
        event.setEventType(eventType);
        event.setTimestamp(LocalDateTime.now());
        event.setDurationSeconds(durationSeconds);
        event.setSeverity(severity);
        return distractionEventRepository.save(event);
    }
    
    public List<MonitoringData> getSessionMonitoringData(Session session) {
        return monitoringDataRepository.findBySession(session);
    }
    
    public List<DistractionEvent> getSessionDistractionEvents(Session session) {
        return distractionEventRepository.findBySession(session);
    }
    
    public Double calculateAverageAttentionScore(Session session) {
        List<MonitoringData> dataList = monitoringDataRepository.findBySession(session);
        if (dataList.isEmpty()) {
            return 0.0;
        }
        return dataList.stream()
                .filter(d -> d.getAttentionScore() != null)
                .mapToDouble(MonitoringData::getAttentionScore)
                .average()
                .orElse(0.0);
    }
}

