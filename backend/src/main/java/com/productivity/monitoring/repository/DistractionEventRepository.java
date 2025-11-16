package com.productivity.monitoring.repository;

import com.productivity.monitoring.model.DistractionEvent;
import com.productivity.monitoring.model.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DistractionEventRepository extends JpaRepository<DistractionEvent, Long> {
    List<DistractionEvent> findBySession(Session session);
    List<DistractionEvent> findBySessionAndTimestampBetween(Session session, LocalDateTime start, LocalDateTime end);
    Long countBySession(Session session);
}

