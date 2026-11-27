package com.northbridge.casevault.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.domain.Pageable;

//saves and loads audit events
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    //the newest audit rows first.
    List<AuditEvent> findAllByOrderByIdDesc(Pageable pageable);

    //the newest rows for one action eg only LOGIN_FAILED
    List<AuditEvent> findByActionOrderByIdDesc(AuditAction action, Pageable pageable);
}