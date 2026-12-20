package com.studysync.service;

import com.studysync.model.User;
import com.studysync.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminAuthorizationService {
    private final AuthService authService;
    private final UserRepository users;

    public AdminAuthorizationService(AuthService authService, UserRepository users) {
        this.authService = authService;
        this.users = users;
    }

    public User requireAdmin(String authorization) {
        User tokenUser = authService.resolveUser(authorization, null, null);
        if (tokenUser == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required.");
        User current = users.findById(tokenUser.getId()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required."));
        if (!"ADMIN".equalsIgnoreCase(current.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required.");
        }
        return current;
    }
}
