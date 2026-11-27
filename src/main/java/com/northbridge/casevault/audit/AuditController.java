package com.northbridge.casevault.audit;

import com.northbridge.casevault.user.CurrentUserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

//this class will show the audit log page, only auditor can access this
@Controller
@PreAuthorize("hasRole('AUDITOR')")
public class AuditController {

    private final AuditEventRepository events;
    private final AuditService audit;
    private final CurrentUserService currentUser;

    public AuditController(AuditEventRepository events, AuditService audit, CurrentUserService currentUser) {
        this.events = events;
        this.audit = audit;
        this.currentUser = currentUser;
    }

    //shows the newest 100 rows or only one action /admin/audit?action=LOGIN_FAILED
    @GetMapping("/admin/audit")
    public String list(@RequestParam(required = false) AuditAction action, Model model) {
        Pageable newest100 = PageRequest.of(0, 100);
        if (action == null) {
            model.addAttribute("events", events.findAllByOrderByIdDesc(newest100));
        } else {
            model.addAttribute("events", events.findByActionOrderByIdDesc(action, newest100));
        }
        //the options for the filter dropdown and which one is chosen.
        model.addAttribute("actions", AuditAction.values());
        model.addAttribute("selected", action);

        //looking at the audit log is itself recorded
        audit.record(currentUser.get(), AuditAction.AUDIT_VIEWED, "AUDIT", null, AuditOutcome.SUCCESS);
        return "admin/audit";
    }
}
