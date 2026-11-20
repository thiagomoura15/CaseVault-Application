package com.northbridge.casevault.audit;

import java.time.Duration;
import java.time.Instant;
import com.northbridge.casevault.user.UserRepository;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

//writes logins, failed logins and logouts to the audit log,
//spring will call each EventListener
@Component
public class LoginAuditListener {

    // One saves audit rows, the other loads and updates users.
    private final AuditService audit;
    private final UserRepository users;

    //spring passes both in when it creates this class
    public LoginAuditListener(AuditService audit, UserRepository users) {
        this.audit = audit;
        this.users = users;
    }

    //successful login: reset the lockout counter and record it.
    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        Authentication auth = event.getAuthentication();
        users.findByUsername(auth.getName()).ifPresent(user -> {
            user.setFailedAttempts(0);
            user.setLockedUntil(null);
            user.setLastLoginAt(Instant.now());
            users.save(user);

            //saves the record to the audit log table
            audit.record(user.getId(), user.getRole(), AuditAction.LOGIN_SUCCESS,
                    null, null, AuditOutcome.SUCCESS, ipOf(auth), null);
        });
    }

    //any failed login: record the username that tried, never the password.
    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        Authentication auth = event.getAuthentication();

        //saves record to table
        audit.record(null, null, AuditAction.LOGIN_FAILED,
                null, null, AuditOutcome.DENIED, ipOf(auth),
                "username=" + shorten(auth.getName()));
    }

    //wrong password: count it and lock the account for 15 minutes after 5.
    @EventListener
    public void onBadPassword(AuthenticationFailureBadCredentialsEvent event) {
        Authentication auth = event.getAuthentication();
        users.findByUsername(auth.getName()).ifPresent(user -> {
            user.setFailedAttempts(user.getFailedAttempts() + 1);
            if (user.getFailedAttempts() >= 5) {
                user.setLockedUntil(Instant.now().plus(Duration.ofMinutes(15)));
                user.setFailedAttempts(0);

                //saves record to table
                audit.record(user.getId(), user.getRole(), AuditAction.ACCOUNT_LOCKED,
                        null, null, AuditOutcome.DENIED, ipOf(auth), null);
            }
            users.save(user);
        });
    }

    //logout: record which user logged out.
    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        Authentication auth = event.getAuthentication();
        users.findByUsername(auth.getName()).ifPresent(user ->

                //saves record to table
                audit.record(user.getId(), user.getRole(), AuditAction.LOGOUT,
                        null, null, AuditOutcome.SUCCESS, ipOf(auth), null));
    }

    //gets the user's IP address from the login request.
    private static String ipOf(Authentication auth) {
        return auth.getDetails() instanceof WebAuthenticationDetails details
                ? details.getRemoteAddress() : null;
    }

    //cuts very long usernames down to 100 characters,
    //from failed username logins due to length
    private static String shorten(String s) {
        return s.length() > 100 ? s.substring(0, 100) : s;
    }
}
