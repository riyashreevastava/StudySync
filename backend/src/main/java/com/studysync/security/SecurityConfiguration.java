package com.studysync.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfiguration {
    @Bean
    UserDetailsService noPasswordAuthentication() {
        // StudySync authenticates with its existing bearer-token service, not Spring's generated dev account.
        return username -> { throw new UsernameNotFoundException("Password authentication is not configured."); };
    }

    @Bean
    SecurityFilterChain studySyncSecurity(HttpSecurity http, BearerTokenAuthenticationFilter bearerFilter) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, exception) ->
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication required.")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/admin/**", "/api/feedback/admin", "/api/feedback/admin/**").hasRole("ADMIN")
                        .anyRequest().permitAll())
                .addFilterBefore(bearerFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
