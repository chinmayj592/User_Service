package com.example.user_service.configurations;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for Postman/testing
                .csrf(csrf -> csrf.disable())
                // Disable CORS (or configure it separately if needed)
                .cors(cors -> cors.disable())
                // Authorization rules
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/users/signup").permitAll() // allow public signup
                        .anyRequest().permitAll() // all others allowed (for now)
                );

        return http.build();
    }
}
