package com.studysync.controller;

import com.studysync.dto.ApiResponse;
import com.studysync.dto.AuthResponseDTO;
import com.studysync.dto.LoginRequestDTO;
import com.studysync.model.User;
import com.studysync.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDTO>> login(@Valid @RequestBody LoginRequestDTO req) {
        AuthResponseDTO response = authService.login(req);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User user = authService.resolveUser(authHeader, emailHeader, studentIdHeader);
        if (user == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized: Please log in."));
        }
        return ResponseEntity.ok(ApiResponse.success("Authenticated user details", user));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidCredentials(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(ex.getMessage()));
    }
}
