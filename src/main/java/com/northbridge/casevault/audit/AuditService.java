package com.northbridge.casevault.audit;

import java.util.UUID;

import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.Role;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

//This class will build each audit row the same way and use AuditEventRepository to save it.
@Service
public class AuditService {

    //The repository that writes to the audit_event table.
    private final AuditEventRepository events;

    //spring passes the repository in when it creates this class
    public AuditService(AuditEventRepository events) {
        this.events = events;
    }

    //Builds one audit row from who did what, to what, with what result and saves it.
    public void record(UUID actorId, Role actorRole, AuditAction action,
                       String targetType, UUID targetId,
                       AuditOutcome outcome, String sourceIp, String detail) {
        events.save(new AuditEvent(actorId, actorRole, action,
                targetType, targetId, outcome, sourceIp, detail));
    }

    //shorter version that takes the user and finds the IP address itself
    public void record(AppUser user, AuditAction action, String targetType,
                       UUID targetId, AuditOutcome outcome) {
        record(user, action, targetType, targetId, outcome, null);
    }

    //same as above with a short detail like a file hash or a rejection reason
    public void record(AppUser user, AuditAction action, String targetType,
                       UUID targetId, AuditOutcome outcome, String detail) {
        record(user.getId(), user.getRole(), action, targetType, targetId, outcome, currentIp(), detail);
    }

    //the IP of the request being handled or null outside a web request.
    private String currentIp() {
        return RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs
                ? attrs.getRequest().getRemoteAddr() : null;
    }
}