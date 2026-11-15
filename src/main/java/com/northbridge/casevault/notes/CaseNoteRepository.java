package com.northbridge.casevault.notes;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

// Saves and loads investigation notes and remediation actions.
public interface CaseNoteRepository extends JpaRepository<CaseNote, UUID> {

    // All notes for one case,
    // oldest first to they read in order.
    List<CaseNote> findByCaseIdOrderByCreatedAtAsc(UUID caseId);
}