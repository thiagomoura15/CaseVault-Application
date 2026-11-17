package com.northbridge.casevault.config;

import com.northbridge.casevault.organisation.OrgType;
import com.northbridge.casevault.organisation.Organisation;
import com.northbridge.casevault.organisation.OrganisationRepository;
import com.northbridge.casevault.user.AppUser;
import com.northbridge.casevault.user.Role;
import com.northbridge.casevault.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

//Component, is what spring uses to find and create this class automatically when the app start
//CommandLineRunner, gives this class run() method, then calls this after app starts up
@Component
public class DataSeeder implements CommandLineRunner {

    //what the seeder needs access too
    //repositories to save organisation and users
    //and the shared BCrypt encode to has the password
    private final OrganisationRepository orgs;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    //demo password for users, read from the seed_password environment variable,
    //so it is never written in code to be leaked or committed to Git.
    @Value("${SEED_PASSWORD}")
    private String seedPassword;

    //constructor, for spring to pass the repositories and encoder automatically (dependency injection)
    public DataSeeder(OrganisationRepository orgs, UserRepository users, PasswordEncoder encoder) {
        this.orgs = orgs;
        this.users = users;
        this.encoder = encoder;
    }

    //runs at start up
    @Override
    public void run(String... args) {

        //only seed an empty database, if any users exist stop
        //so when ever you stp and start the application it doesnt duplicate
        if (users.count() > 0) return;

        //create the organisations (synthetic data)
        //PROVIDER is "Northbridge", CLIENT is "Knox Ltd" and "LDX Industries"
        Organisation northbridge = orgs.save(new Organisation("Northbridge Cyber Response", OrgType.PROVIDER));
        Organisation knox = orgs.save(new Organisation("Knox Ltd", OrgType.CLIENT));
        Organisation ldx = orgs.save(new Organisation("LDX Industries", OrgType.CLIENT));

        //create a client user for each organisation
        //encoder.encode() hashes the password with BCrypt
        //called separately for each user to ensure that it gains a random salt and different hash everytime.
        //even though password is the same for (testing purposes only).
        users.save(new AppUser(knox.getId(), "client.knox", encoder.encode(seedPassword), Role.CLIENT_USER));
        users.save(new AppUser(ldx.getId(), "client.ldx", encoder.encode(seedPassword), Role.CLIENT_USER));

        //create user for each staff role in northbridge (analyst, case manager, auditor)
        users.save(new AppUser(northbridge.getId(), "analyst1", encoder.encode(seedPassword), Role.ANALYST));
        users.save(new AppUser(northbridge.getId(), "manager1", encoder.encode(seedPassword), Role.CASE_MANAGER));
        users.save(new AppUser(northbridge.getId(), "auditor1", encoder.encode(seedPassword), Role.AUDITOR));
    }
}
