package com.studysync.controller;

import com.studysync.model.User;
import com.studysync.service.AuthService;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

abstract class AcademicControllerSupport {
    private final AuthService authService;
    protected AcademicControllerSupport(AuthService authService) { this.authService = authService; }
    protected User authenticatedUser(String authorization) {
        User user = authService.resolveUser(authorization, null, null);
        if (user == null) throw new ResponseStatusException(UNAUTHORIZED, "Authentication required.");
        return user;
    }
}
