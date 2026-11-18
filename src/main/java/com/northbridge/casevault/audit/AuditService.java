package com.northbridge.casevault.audit;

import java.util.UUID;
import com.northbridge.casevault.user.Role;
import org.springframework.stereotype.Service;

// One shared place that saves audit rows, so every feature logs the same way.
@Service
public class AuditService {

    //The repository that writes to the audit_event table.
    private final AuditEventRepository events;

    //spring passes the repository in when it creates this class
    public AuditService(AuditEventRepository events) {
        this.events = events;
    }

    // Builds one audit row from who did what, to what, with what result and saves it.
    public void record(UUID actorId, Role actorRole, AuditAction action,
                       String targetType, UUID targetId,
                       AuditOutcome outcome, String sourceIp, String detail) {
        events.save(new AuditEvent(actorId, actorRole, action,
                targetType, targetId, outcome, sourceIp, detail));
    }
}