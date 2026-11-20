package com.northbridge.casevault.user;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

//find ths user who is logged in for the current request
@Service
public class CurrentUserService {

    private final UserRepository users;

    public CurrentUserService(UserRepository users) {
        this.users = users;
    }

    //spring security remembers the username after login, then will load the full user from the database
    public AppUser get() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return users.findByUsername(username).orElseThrow();
    }
}
