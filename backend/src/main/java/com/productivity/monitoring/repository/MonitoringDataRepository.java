package com.productivity.monitoring.repository;

import com.productivity.monitoring.model.MonitoringData;
import com.productivity.monitoring.model.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MonitoringDataRepository extends JpaRepository<MonitoringData, Long> {
    List<MonitoringData> findBySession(Session session);
    List<MonitoringData> findBySessionAndTimestampBetween(Session session, LocalDateTime start, LocalDateTime end);
}

