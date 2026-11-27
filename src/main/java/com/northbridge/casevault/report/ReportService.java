package com.northbridge.casevault.report;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.northbridge.casevault.audit.AuditAction;
import com.northbridge.casevault.audit.AuditOutcome;
import com.northbridge.casevault.audit.AuditService;
import com.northbridge.casevault.cases.CaseService;
import com.northbridge.casevault.cases.IncidentCase;
import com.northbridge.casevault.notes.CaseNote;
import com.northbridge.casevault.notes.NoteKind;
import com.northbridge.casevault.notes.NoteService;
import com.northbridge.casevault.user.AppUser;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final CaseService caseService;
    private final NoteService notes;
    private final AuditService audit;

    public ReportService (CaseService caseService, NoteService notes, AuditService audit){
        this.caseService = caseService;
        this.notes = notes;
        this.audit = audit;
    }

    public CaseReport buildReport(UUID caseId, AppUser user) {
        //same gate as the case page, 404 if not allowed
        IncidentCase c = caseService.getCaseForUser(caseId, user);

        //only remediation notes, internal analyst notes never go in a report
        List<String> actions = new ArrayList<>();
        for (CaseNote note : notes.listForCase(caseId, user)) {
            if (note.getKind() == NoteKind.REMEDIATION) {
                actions.add(note.getBody());
            }
        }
        //record who viewed which report
        audit.record(user, AuditAction.REPORT_VIEWED, "CASE", caseId, AuditOutcome.SUCCESS);
        return new CaseReport(c.getTitle(), c.getCategory().name(), c.getSeverity().name(),
                c.getStatus().name(), actions);
    }
}

