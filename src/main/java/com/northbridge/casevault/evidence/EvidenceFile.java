package com.northbridge.casevault.evidence;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

//creates EvidenceFile table if there isnt one already
//each object will be one uploaded file's details

@Entity
public class EvidenceFile {

    //id is the primary key
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    //which case the evidence belongs to
    @Column(nullable = false)
    private UUID caseId;

    //name of the file as the user uploaded it, eg "phishing-email.pdf"
    //only used for display and never as a path
    @Column(nullable = false, length = 255)
    private String originalName;

    //the random name the file is saved under on disk, eg "3fdf4vf-...."
    //stops path traversal tricks and guessable file names
    @Column(nullable = false, unique = true)
    private String storedName;

    //Tika detects the real file type
    @Column(nullable = false)
    private String contentType;

    //file size in bytes (upload limit 10MB)
    private long sizeBytes;

    //(Hash function) SHA-256 fingerprint  of the file
    // to prove it hasn't been altered when re-downloading.
    @Column(length = 64)
    private String sha256;

    //see who uploaded and when
    @Column(nullable = false)
    private UUID uploadedBy;
    private Instant uploadedAt = Instant.now();

    //empty constructor hibernate used to load a evidence file from database
    protected EvidenceFile() {}

    //public constructor used to create a new evidence file
    public EvidenceFile(UUID caseId, String originalName, String storedName, String contentType, long sizeBytes, String sha256, UUID uploadedBy) {
        this.caseId = caseId;
        this.originalName = originalName;
        this.storedName = storedName;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.sha256 = sha256;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = Instant.now();
    }

    //getters so other classes can get access to these values
    public UUID getId() {return id;}
    public UUID getCaseId() {return caseId;}
    public String getOriginalName() {return originalName;}
    public String getStoredName() {return storedName;}
    public String getContentType() {return contentType;}
    public long getSizeBytes() {return sizeBytes;}
    public String getSha256() {return sha256;}
    public UUID getUploadedBy() {return uploadedBy;}
    public Instant getUploadedAt() {return uploadedAt;
    }

    //no setters as evidence must never change after it's been uploaded
    //as the investigation will no longer be trusted if altered
}
