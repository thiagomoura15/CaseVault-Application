package com.northbridge.casevault.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

//Configuration tells spring to read this class at startup and run its @Bean methods.
//without it, the bean below is never created.

@Configuration
public class SecurityConfig {

    // @Bean is used to create one shared BCrypt encoder that any class can ask for
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
