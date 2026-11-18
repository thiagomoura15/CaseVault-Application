package com.northbridge.casevault.user;

import java.time.Instant;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

//this class, is used to fetch user from database,
//to check if it matches the users inputs in login page

//Service will create this class at start up and look after it
//implements UserDetailsService which is used to look up users
@Service
public class DbUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public DbUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        //Look the user up. If they don't exist, spring still shows the same
        //generic "invalid" message, so attackers wont be able tell if the username exists.
        AppUser user = users.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        //set to unlocked as default, if passed to many attempts will be locked out
        boolean locked = user.getLockedUntil() != null
                && user.getLockedUntil().isAfter(Instant.now());

        //turns the AppUser into the UserDetails object spring security understands.
        return User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .disabled(!user.isEnabled())
                .accountLocked(locked)
                .build();
    }
}
