package com.northbridge.casevault.audit;

import com.northbridge.casevault.user.Role;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

//creates this AuditEvent table if there isn't one already
//each object will be an audit log entry

@Entity
public class AuditEvent {

    //id is the generated primary key
    //this one will not be random UUID, will just be 1, 2, 3...
    //so events stay in order and guessable ID's is fine here
    //because only auditors can see these events
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    //when the action occurred
    @Column(nullable = false)
    private Instant occurredAt = Instant.now();

    //id of user that performed action
    private UUID actorId;

    //role of user that performed the action
    @Enumerated(EnumType.STRING)
    private Role actorRole;

    // What action happened from the fixed list
    //eg "LOGIN_FAILED" or "CASE_VIEWED" etc
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private AuditAction action;

    //what is was done to and with the id
    private String targetType;
    private UUID targetId;

    //"SUCCESS" or "DENIED"
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuditOutcome outcome;

    //users IP address
    private String sourceIp;

    //short description of action, no passwords or secrets
    @Column(length = 1000)
    private String detail;

    //empty constructor hibernate uses to load a row from database
    protected AuditEvent() {}

    //public constructor used to record a new event
    public AuditEvent(UUID actorId, Role actorRole, AuditAction action, String targetType, UUID targetId, AuditOutcome outcome, String sourceIp, String detail) {
        this.actorId = actorId;
        this.actorRole = actorRole;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.outcome = outcome;
        this.sourceIp = sourceIp;
        this.detail = detail;
    }

    //Getters to allow other classes to access these values
    public long getId() {return id;}
    public Instant getOccurredAt() {return occurredAt;}
    public UUID getActorId() {return actorId;}
    public Role getActorRole() {return actorRole;}
    public AuditAction getAction() {return action;}
    public String getTargetType() {return targetType;}
    public UUID getTargetId() {return targetId;}
    public AuditOutcome getOutcome() {return outcome;}
    public String getSourceIp() {return sourceIp;}
    public String getDetail() {return detail;}

    //setter as audit log is insert only and once its been recorded
    //an event shouldn't be changed through the application (SR-05, MC-10)

}
