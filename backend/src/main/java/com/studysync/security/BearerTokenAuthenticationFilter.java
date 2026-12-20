package com.studysync.security;

import com.studysync.model.User;
import com.studysync.repository.UserRepository;
import com.studysync.service.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class BearerTokenAuthenticationFilter extends OncePerRequestFilter {
    private final AuthService authService;
    private final UserRepository users;

    public BearerTokenAuthenticationFilter(AuthService authService, UserRepository users) {
        this.authService = authService;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            User tokenUser = authService.resolveUser(header, null, null);
            if (tokenUser != null) {
                User current = users.findById(tokenUser.getId()).orElse(null);
                if (current != null) {
                    var authentication = new UsernamePasswordAuthenticationToken(current, null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + current.getRole().toUpperCase())));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }
        chain.doFilter(request, response);
    }
}
