package com.productivity.monitoring.repository;

import com.productivity.monitoring.model.Session;
import com.productivity.monitoring.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByUser(User user);
    List<Session> findByUserAndStartTimeBetween(User user, LocalDateTime start, LocalDateTime end);
    Optional<Session> findByUserAndStatus(User user, Session.SessionStatus status);
    List<Session> findByStatus(Session.SessionStatus status);
}

