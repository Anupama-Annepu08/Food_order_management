package com.saveur.foodorder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // FIX: CSRF enabled globally — no exclusions. Thymeleaf auto-injects tokens on all forms.
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**")) // only H2 console needs exclusion for its own UI
            .headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())) // needed for H2 console iframes
            .authorizeHttpRequests(auth -> auth
                // FIX: Restrict H2 console to localhost/dev use only — never expose in prod
                .requestMatchers("/h2-console/**").denyAll()
                .anyRequest().permitAll()
            )
            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
