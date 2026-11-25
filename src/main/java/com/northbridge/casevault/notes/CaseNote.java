package com.northbridge.casevault.notes;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

//creates case note table if it doesn't exist
//each object will be one note for a case

@Entity
public class CaseNote {

    //id will be the primary key
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    //which case notes belongs to who
    @Column(nullable = false)
    private UUID caseId;

    //who wrote the note
    @Column(nullable = false)
    private UUID authorID;

    //enum value into text (either "NOTE" OR "REMEDIATION")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NoteKind kind;

    //the note itself, max 10,000 characters to stop huge inputs
    //stored as plain text and escaped with th:text when shown
    @Column(nullable = false, length = 10000)
    private String body;

    //when the note was written, will automatically record when
    private Instant createdAt = Instant.now();

    //empty constructor hibernate uses to load a case note from the database
    protected CaseNote() {};

    //public constructor used to create a new case notes
    public CaseNote(UUID caseId, UUID authorID, NoteKind kind, String body) {
        this.caseId = caseId;
        this.authorID = authorID;
        this.kind = kind;
        this.body = body;
        this.createdAt = Instant.now();
    }

    //getters so other classes can use these values
    public UUID getId() {return id;}
    public UUID getCaseId() {return caseId;}
    public UUID getAuthorID() {return authorID;}
    public NoteKind getKind() {return kind;}
    public String getBody() {return body;}
    public Instant getCreatedAt() {return createdAt;}

    //no setters as a note is a record of what someone found out at some point,
    //so once it is written it is not changed.

}
