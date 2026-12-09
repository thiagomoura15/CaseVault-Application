package com.northbridge.casevault.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.web.session.HttpSessionEventPublisher;

//This class is the security setup which will include
//password hashing, login/logout rules, sessions and security headers
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    //@Bean is used to create one shared BCrypt encoder that any class can ask for
    //changed the work factor to 12, to slow down between attempts
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    //keeps a list of who is logged in and their sessions,
    //so an accounts sessions can be ended
    @Bean
    SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    //tells the session list when a session ends (logout or timeout),
    //so the list stays accurate
    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    //every request will pass through this first,
    //it will decide which page needs login, how login and logout will work,
    //how sessions are protected and which security headers are sent
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                //only the login page, CSS and error page are public, everything else needs login.
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/error").permitAll()
                        .anyRequest().authenticated())

                //use own login page and go to the home page after logging in.
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())

                //logging out destroys the session and deletes the session cookie.
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))

                //give a new session ID at login, allow one session per user and use the shared session list
                .sessionManagement(session -> session
                        .sessionFixation(fix -> fix.changeSessionId())
                        .maximumSessions(1)
                        .sessionRegistry(sessionRegistry())
                        .expiredUrl("/login?expired"))

                //only load content from our own site, never show the app inside another site,
                //only let forms submit to our own site and stop the page's base address being changed.
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src 'self'; frame-ancestors 'none'; form-action 'self'; base-uri 'self'")));

        return http.build();
    }
}

