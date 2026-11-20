package com.northbridge.casevault.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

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

                //give a new session ID at login and allow only one session per user.
                .sessionManagement(session -> session
                        .sessionFixation(fix -> fix.changeSessionId())
                        .maximumSessions(1))

                //only load content from our own site and never show the app inside another site.
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src 'self'; frame-ancestors 'none'")));

        return http.build();
    }
}

