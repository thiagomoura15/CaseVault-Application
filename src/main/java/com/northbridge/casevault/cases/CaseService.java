package com.northbridge.casevault.cases;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.northbridge.casevault.audit.AuditAction;
import com.northbridge.casevault.audit.AuditOutcome;
import com.northbridge.casevault.audit.AuditService;
import com.northbridge.casevault.common.BadRequestException;
import com.northbridge.casevault.common.NotFoundException;
import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.Role;
import com.northbridge.casevault.user.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

//This class will check access for every case action and use CaseRepository to load and save cases.
@Service
public class CaseService {

    //helpers
    private final CaseRepository cases;
    private final UserRepository users;
    private final AccessPolicy policy;
    private final AuditService audit;

    //spring passes all four when class is created
    public CaseService(CaseRepository cases, UserRepository users,
                       AccessPolicy policy, AuditService audit) {
        this.cases = cases;
        this.users = users;
        this.policy = policy;
        this.audit = audit;
    }

    //each role only gets the cases its able to see
    public List<IncidentCase> listForUser(AppUser user) {
        Role role = user.getRole();

        if (role == Role.CLIENT_USER) {
            //clients sees every case from their own organisation
            return cases.findByOrgId(user.getOrgId());
        } else if (role == Role.ANALYST) {
            //analysts only see cases assigned to them
            return cases.findByAssignedAnalystId(user.getId());
        } else if (role == Role.CASE_MANAGER) {
            //managers can see every case
            return cases.findAll();
        } else {
            //auditors will see an empty list
            return List.of();
        }
    }

    //searches case titles but only the cases this user can see and maximum 50 results
    public List<IncidentCase> searchForUser(AppUser user, String term) {

        //remove spaces at the ends and cut very long search words to 100 characters
        String clean = term.trim();
        if (clean.length() > 100) {
            clean = clean.substring(0, 100);
        }
        //only the first 50 matches, so one search can't load the whole table
        Pageable first50 = PageRequest.of(0, 50);
        Role role = user.getRole();
        if (role == Role.CLIENT_USER) {
            return cases.findByOrgIdAndTitleContainingIgnoreCase(user.getOrgId(), clean, first50);
        } else if (role == Role.ANALYST) {
            return cases.findByAssignedAnalystIdAndTitleContainingIgnoreCase(user.getId(), clean, first50);
        } else if (role == Role.CASE_MANAGER) {
            return cases.findByTitleContainingIgnoreCase(clean, first50);
        } else {
            //auditors see no case content, so they get no results
            return List.of();
        }
    }

    //keeps only the cases with the chosen status,
    //if no status is chosen it will keep them all.
    public List<IncidentCase> filterByStatus(List<IncidentCase> found, CaseStatus status) {
        if (status == null) {
            return found;
        }
        List<IncidentCase> result = new ArrayList<>();
        for (IncidentCase c : found) {
            if (c.getStatus() == status) {
                result.add(c);
            }
        }
        return result;
    }

    //every lookup of one case goes through here.
    public IncidentCase getCaseForUser(UUID caseId, AppUser user) {
        //load the case or give a 404 if no case has the id
        IncidentCase c = cases.findById(caseId).orElseThrow(NotFoundException::new);


        //check with AccessPolicy whether this user can see the case
        if (!policy.canView(user, c)) {
            //if they cannot then record the attempt in the audit log
            audit.record(user, AuditAction.CASE_ACCESS_DENIED, "CASE", caseId, AuditOutcome.DENIED);
            //then give the same 404, so attackers cant learn if the case actually exists
            throw new NotFoundException();
        }
        //allowed and will hand the case back.
        return c;
    }

    //to view the case will check access and then record that it was viewed
    public IncidentCase viewCase(UUID caseId, AppUser user) {
        IncidentCase c = getCaseForUser(caseId, user);
        audit.record(user, AuditAction.CASE_VIEWED, "CASE", caseId, AuditOutcome.SUCCESS);
        return c;
    }

    //creating a case from the form the user filled in.
    public IncidentCase createCase(CreateCaseForm form, AppUser user) {
        //only roles allowed to create can continue, if they cannot it returns a 403 error.
        if (!policy.canCreate(user)) {
            throw new AccessDeniedException("Not allowed to create cases");
        }
        //builds the case using the fields in the form
        //the organisation and creator come from the logged-in user
        IncidentCase c = new IncidentCase(user.getOrgId(), form.getTitle(), form.getDescription(),
                form.getCategory(), form.getSeverity(), user.getId());

        //then saves case to the database
        cases.save(c);

        //finally records who created it
        audit.record(user, AuditAction.CASE_CREATED, "CASE", c.getId(), AuditOutcome.SUCCESS);
        return c;
    }

    //assigning an analyst, refuses anyone who isn't a case manager or 403 error is returned
    @PreAuthorize("hasRole('CASE_MANAGER')")
    public void assignAnalyst(UUID caseId, UUID analystId, AppUser user) {
        IncidentCase c = getCaseForUser(caseId, user);

        //finds the chosen user and makes sure they are an analyst
        AppUser analyst = users.findById(analystId)
                .filter(u -> u.getRole() == Role.ANALYST)
                .orElseThrow(NotFoundException::new);

        //assign them, saves it and records it
        c.setAssignedAnalystId(analyst.getId());
        cases.save(c);
        audit.record(user, AuditAction.ANALYST_ASSIGNED, "CASE", caseId, AuditOutcome.SUCCESS);
    }

    //changing the status of a case, which only Case managers can do
    @PreAuthorize("hasRole('CASE_MANAGER')")
    public void changeStatus(UUID caseId, CaseStatus status, AppUser user) {
        IncidentCase c = getCaseForUser(caseId, user);

        // Refuse jumps that skip a step, e.g. OPEN straight to CLOSED.
        if (!c.getStatus().canMoveTo(status)) {
            throw new BadRequestException();
        }
        //sets the new status, saves it and then records it
        c.setStatus(status);
        cases.save(c);
        audit.record(user, AuditAction.CASE_STATUS_CHANGED, "CASE", caseId, AuditOutcome.SUCCESS);
    }
}