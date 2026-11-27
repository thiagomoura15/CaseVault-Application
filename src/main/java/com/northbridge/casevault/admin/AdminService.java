package com.northbridge.casevault.admin;

import java.util.List;
import java.util.UUID;
import com.northbridge.casevault.audit.AuditAction;
import com.northbridge.casevault.audit.AuditOutcome;
import com.northbridge.casevault.audit.AuditService;
import com.northbridge.casevault.common.BadRequestException;
import com.northbridge.casevault.common.NotFoundException;
import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

//this class will turn user accounts on and off and record who did it.
@Service
public class AdminService {

    private final UserRepository users;
    private final AuditService audit;
    private final SessionRegistry sessions;

    public AdminService(UserRepository users, AuditService audit, SessionRegistry sessions) {
        this.users = users;
        this.audit = audit;
        this.sessions = sessions;
    }

    //list of every account for the auditors user list
    @PreAuthorize("hasRole('AUDITOR')")
    public List<AppUser> listUsers() {
        return users.findAll();
    }

    //turns one account on or off
    @PreAuthorize("hasRole('AUDITOR')")
    public void setEnabled(UUID userId, boolean enabled, AppUser admin) {
        //stops the auditor from disabling there account
        if (userId.equals(admin.getId())) {
            throw new BadRequestException();
        }
        AppUser target = users.findById(userId).orElseThrow(NotFoundException::new);
        target.setEnabled(enabled);
        users.save(target);

        //a disabled account is logged out everywhere straight away, not just at its next login
        if (!enabled) {
            endSessions(target.getUsername());
        }

        //record who changed which account (accountable administration).
        AuditAction action;
        if (enabled) {
            action = AuditAction.ACCOUNT_ENABLED;
        } else {
            action = AuditAction.ACCOUNT_DISABLED;
        }
        audit.record(admin, action, "USER", userId, AuditOutcome.SUCCESS, "username=" + target.getUsername());
    }

    //ends every live session of this user and their next click sends them to the login page
    private void endSessions(String username) {
        for (Object loggedInUser : sessions.getAllPrincipals()) {

            //each logged-in user is a UserDetails; match it by username.
            if (loggedInUser instanceof UserDetails details && details.getUsername().equals(username)) {
                for (SessionInformation session : sessions.getAllSessions(loggedInUser, false)) {
                    session.expireNow();
                }
            }
        }
    }
}