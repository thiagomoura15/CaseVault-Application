package com.northbridge.casevault.common;

import java.util.UUID;
import com.northbridge.casevault.audit.AuditAction;
import com.northbridge.casevault.audit.AuditOutcome;
import com.northbridge.casevault.audit.AuditService;
import com.northbridge.casevault.user.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

//this class will catch every error from the controllers and show a safe error page instead
@ControllerAdvice
public class GlobalErrorHandler {

    //writes the real error to the terminal so I can see it, users never see this
    private static final Logger log = LoggerFactory.getLogger(GlobalErrorHandler.class);

    private final AuditService audit;
    private final CurrentUserService currentUser;

    public GlobalErrorHandler(AuditService audit, CurrentUserService currentUser) {
        this.audit = audit;
        this.currentUser = currentUser;
    }

    //picks the right status and a plain message,
    //unexpected errors also get a reference code
    @ExceptionHandler(Exception.class)
    public String handle(Exception ex, HttpServletRequest request,
                         HttpServletResponse response, Model model) {
        int status;
        String message;
        if (ex instanceof NotFoundException || ex instanceof NoResourceFoundException
                || ex instanceof MethodArgumentTypeMismatchException) {

            //a missing page, a bad id or a case the user may not see (never will say which case)
            status = 404;
            message = "Page not found.";
        } else if (ex instanceof BadRequestException) {
            status = 400;
            message = "That request wasn't valid.";
        } else if (ex instanceof AccessDeniedException) {
            status = 403;
            message = "You don't have permission to do that.";

            //record the blocked attempt eg a client trying a case-manager action (MC-04)
            audit.record(currentUser.get(), AuditAction.ACTION_DENIED, "URL", null,
                    AuditOutcome.DENIED, "path=" + clean(request.getRequestURI()));

            //if file is too big
        } else if (ex instanceof MaxUploadSizeExceededException) {
            status = 413;
            message = "That file is too big. The limit is 10 MB.";
        } else {
            //anything else is a bug, log the details with a short code and show the user only the code
            status = 500;
            message = "Something went wrong. Quote the reference below if you report it.";
            String reference = UUID.randomUUID().toString().substring(0, 8);
            log.error("Unexpected error, reference {}, on {}", reference, clean(request.getRequestURI()), ex);
            model.addAttribute("reference", reference);
        }
        response.setStatus(status);
        model.addAttribute("status", status);
        model.addAttribute("message", message);
        return "error";
    }

    //keeps log all in one line, so nobody can fake log lines (CWE-117).
    private String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("[\\r\\n]", "_");
    }
}