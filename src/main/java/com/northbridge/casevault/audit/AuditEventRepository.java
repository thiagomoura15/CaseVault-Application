package com.northbridge.casevault.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

// Saves and loads audit events
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    // Every event, newest first
    List<AuditEvent> findAllByOrderByOccurredAtDesc();

    // Everything one user did, newest first for when investigating one account
    List<AuditEvent> findByActorIdOrderByOccurredAtDesc(UUID actorId);
}