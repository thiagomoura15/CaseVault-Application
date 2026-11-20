package com.northbridge.casevault.cases;

import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.Role;
import org.springframework.stereotype.Component;

//Access controls, decides who can do what with a case
@Component
public class AccessPolicy {

    //clients can see their own organisations cases,
    //analysts can only see assigned cases
    //case managers can view all
    //auditors can see none
    public boolean canView(AppUser user, IncidentCase c) {
        Role role = user.getRole();

        //allowed only if the case belongs to the client's organisation
        if (role == Role.CLIENT_USER) {
            return c.getOrgId().equals(user.getOrgId());
            //allowed only if this analyst is assigned to the case
        } else if (role == Role.ANALYST) {
            return user.getId().equals(c.getAssignedAnalystId());
            //case managers can see every case
        } else if (role == Role.CASE_MANAGER) {
            return true;
        } else {
            // Auditors cannot view any cases
            return false;
        }
    }

    //only clients can create cases
    public boolean canCreate(AppUser user) {
        return user.getRole() == Role.CLIENT_USER;
    }
    //only case managers can change status and assign analysts
    public boolean canManage(AppUser user) {
        return user.getRole() == Role.CASE_MANAGER;
    }
}
