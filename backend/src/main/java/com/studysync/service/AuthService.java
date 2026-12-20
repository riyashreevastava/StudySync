package com.studysync.service;

import com.studysync.dto.AuthResponseDTO;
import com.studysync.dto.LoginRequestDTO;
import com.studysync.model.User;
import com.studysync.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final Map<String, User> tokenStore = new ConcurrentHashMap<>();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Encode a plain-text password using BCrypt.
     * Used by DataInitializer when seeding users.
     */
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * Checks whether a raw password matches the stored encoded password.
     * Supports both BCrypt hashes (new) and plain-text passwords (legacy migration).
     */
    public boolean passwordMatches(String rawPassword, String storedPassword) {
        if (storedPassword != null && storedPassword.startsWith("$2")) {
            // BCrypt hash
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        // Legacy plain-text comparison (for accounts not yet migrated)
        return rawPassword.equals(storedPassword);
    }

    public AuthResponseDTO login(LoginRequestDTO req) {
        Optional<User> userOpt = userRepository.findByEmail(req.getEmail().toLowerCase().trim());
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        User user = userOpt.get();
        if (!passwordMatches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        String token = "studysync-token-" + UUID.randomUUID().toString();
        tokenStore.put(token, user);

        return new AuthResponseDTO(token, user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }

    public User resolveUser(String authHeader, String emailHeader, String studentIdHeader) {
        // 1. Try Token
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            User user = tokenStore.get(token);
            if (user != null) {
                return user;
            }
        }

        // 2. Try Header Email — resolve the actual user from DB to enforce ownership
        if (emailHeader != null && !emailHeader.isBlank()) {
            Optional<User> userOpt = userRepository.findByEmail(emailHeader.toLowerCase().trim());
            if (userOpt.isPresent()) {
                return userOpt.get();
            }
            // If email was provided but not found, do NOT fall through to studentId or default
            return null;
        }

        // 3. Try Header StudentId
        if (studentIdHeader != null && !studentIdHeader.isBlank()) {
            try {
                Long id = Long.parseLong(studentIdHeader.trim());
                Optional<User> userOpt = userRepository.findById(id);
                if (userOpt.isPresent()) {
                    return userOpt.get();
                }
            } catch (NumberFormatException ignored) {}
            // If studentId was provided but not found, return null (reject)
            return null;
        }

        // 4. No identity provided — return null (caller will reject with 401)
        return null;
    }
}
