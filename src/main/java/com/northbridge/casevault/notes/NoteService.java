package com.northbridge.casevault.notes;

import java.util.List;
import java.util.UUID;
import com.northbridge.casevault.audit.AuditAction;
import com.northbridge.casevault.audit.AuditOutcome;
import com.northbridge.casevault.audit.AuditService;
import com.northbridge.casevault.cases.AccessPolicy;
import com.northbridge.casevault.cases.CaseService;
import com.northbridge.casevault.cases.IncidentCase;
import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.Role;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class NoteService {
    private final CaseNoteRepository notes;
    private final CaseService caseService;
    private final AccessPolicy policy;
    private final AuditService audit;

    public NoteService(CaseNoteRepository notes, CaseService caseService,
                       AccessPolicy policy, AuditService audit) {
        this.notes = notes;
        this.caseService = caseService;
        this.policy = policy;
        this.audit = audit;
    }

// notes that each user is allowed to view for each case
    public List<CaseNote> listForCase(UUID caseId, AppUser user) {
        caseService.getCaseForUser(caseId, user);
        List<CaseNote> all = notes.findByCaseIdOrderByCreatedAtAsc(caseId);
        // Clients only see remediation steps, not internal staff notes.
        if (user.getRole() == Role.CLIENT_USER) {
            return all.stream().filter(n -> n.getKind() == NoteKind.REMEDIATION).toList();
        }
        return all;
    }

    //if user is allowed they can add a note
    public void addNote(UUID caseId, AddNoteForm form, AppUser user) {
        IncidentCase c = caseService.getCaseForUser(caseId, user);

        //only the assigned analyst or a manager can write
        if (!policy.canAddNote(user, c)) {
            throw new AccessDeniedException("Not allowed to add notes");
        }

        CaseNote note = new CaseNote(caseId, user.getId(), form.getKind(), form.getBody());
        notes.save(note);

        //record the note's id and never its text, so the audit log holds no sensitive content
        audit.record(user, AuditAction.NOTE_ADDED, "NOTE", note.getId(), AuditOutcome.SUCCESS);
    }
}
