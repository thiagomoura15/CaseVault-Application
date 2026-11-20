package com.northbridge.casevault.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<AppUser, UUID> {

    //finds user by login name, Spring Security uses this at login
    Optional<AppUser> findByUsername(String username);

    //
    List<AppUser> findByRole(Role role);

    //All users in one organisation
    List<AppUser> findByOrgId(UUID orgId);

    List<AppUser> Role(Role role);
}
