package com.northbridge.casevault.evidence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

// Saves and loads evidence file records
public interface EvidenceFileRepository extends JpaRepository<EvidenceFile, UUID> {

    // All evidence for one case.
    List<EvidenceFile> findByCaseId(UUID caseId);
}