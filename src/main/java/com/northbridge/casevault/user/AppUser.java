package com.northbridge.casevault.user;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

//Creates AppUser table if there isnt one
//Each object will be a user who is allowed to log in to CaseVault

@Entity
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    //Organisation user belongs too, client o
    @Column(nullable = false)
    private UUID orgId;

    //usernames cannot be repeated, cannot be null and max 50 characters
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    //bcrypt hash of password, real password never stored
    @Column(nullable = false)
    private String passwordHash;

    //user must have a role
    //enum value stored as text ("CLIENT_USER, ANALYST" etc)
    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private Role role;

    //false if account is disable by admin, so user can log in anymore
    private boolean enabled = true;

    //(SR-04), count of failed logins, when lockout ends
    private int failedAttempts = 0;
    private Instant lockedUntil;

    //When the user last logged in successfully, spot unused accounts,
    // or misuse at weird times
    private Instant lastLoginAt;

    //empty constructor used to load a user from the database
    protected AppUser() {}

    //public constructor used to create new users
    public AppUser(UUID orgId, String username, String passwordHash, Role role) {
        this.orgId = orgId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    //getters to let other classes read the values
    public UUID getId() {return id;}
    public UUID getOrgId() {return orgId;}
    public String getUsername() {return username;}
    public String getPasswordHash() {return passwordHash;}
    public Role getRole() {return role;}
    public boolean isEnabled() {return enabled;}
    public Instant getLastLoginAt() {return lastLoginAt;}
    public int getFailedAttempts() {return failedAttempts;}
    public Instant getLockedUntil() {return lockedUntil;}

    //setters for things that are able to change, no setters for orgId, username or role,
    //so that a user cannot be moved to a different Organisation or given a higher role by accident
    //setters for failed attemps and locked until, to help prevent brute force attacks
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    public void setLastLoginAt(Instant lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
    public void setFailedAttempts(int failedAttempts) {this.failedAttempts = failedAttempts;}
    public void setLockedUntil(Instant lockedUntil) {this.lockedUntil = lockedUntil;}
}
