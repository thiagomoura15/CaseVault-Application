package com.northbridge.casevault.cases;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

//creates table IncidentCase if there isn't one already
//each object will be one reported incident

@Entity
public class IncidentCase {

    //Id as primary key and will generate
    // a random unique ID for each row using UUID
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    //case needs to belong to an Organisation
    @Column(nullable = false)
    private UUID orgId;

    //Short summary of incident that is limited to 200 characters
    //to prevent large inputs
    @Column(nullable = false, length = 200)
    private String title;

    //Longer explanation of incident limited to 5000 characters
    @Column(length = 5000)
    private String description;

    //stores the enum value as text ("PHISHING" etc)
    //type of incident that the case is experiencing
    @Enumerated(EnumType.STRING)
    private Category category;

    //stores the enum value as text ("LOW, MEDIUM, HIGH, CRITICAL ")
    //how serve the incident is
    @Enumerated(EnumType.STRING)
    private Severity severity;

    //stores the enum value as text ("OPEN, IN_PROGRESS, RESOLVED, CLOSED")
    //at what point the case is, every case starts on open
    @Enumerated(EnumType.STRING)
    private CaseStatus status = CaseStatus.OPEN;

    //analyst that is working on the case,
    //will be empty until case manager assigns one
    //analyst's can only see cases when this is their own id
    private UUID assignedAnalystId;

    //the user who created the case
    private UUID createdBy;

    //when the case was created, set automatically to now
    private Instant createdAt = Instant.now();

    //when the case was last changed
    private Instant updatedAt;

    //when the cases data should be deleted
    private Instant retentionUntil;

    //empty constructor used to rebuild object when loading from database
    //protected to prevent code from calling this constructor
    protected IncidentCase() {}

    //public constructor to be able to create a new case
    public IncidentCase(UUID orgId, String title, String description, Category category, Severity severity, UUID createdBy) {
        this.orgId = orgId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.severity = severity;
        this.createdBy = createdBy;
    }

    //getters which allow other classes to read the values
    public UUID getId() { return id; }
    public UUID getOrgId() { return orgId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public Severity getSeverity() { return severity; }
    public CaseStatus getStatus() { return status; }
    public UUID getAssignedAnalystId() { return assignedAnalystId; }
    public UUID getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getRetentionUntil() { return retentionUntil; }

    //setters for things that are allowed to change after creation
    //id, orgId, createdBy and createdAt dont need setters,
    // as they will never change
    //everytime they change it will record the update
    public void setCategory(Category category) {
        this.category = category;
        this.updatedAt = Instant.now();
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
        this.updatedAt = Instant.now();
    }

    public void setStatus(CaseStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void setAssignedAnalystId(UUID assignedAnalystId) {
        this.assignedAnalystId = assignedAnalystId;
        this.updatedAt = Instant.now();
    }

    public void setRetentionUntil(Instant retentionUntil) {
        this.retentionUntil = retentionUntil;
    }
}

