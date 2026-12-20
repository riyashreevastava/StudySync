package com.studysync.controller;

import com.studysync.dto.ApiResponse;
import com.studysync.dto.NotificationDTO;
import com.studysync.dto.UnreadCountDTO;
import com.studysync.model.User;
import com.studysync.service.AuthService;
import com.studysync.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;
    private final AuthService authService;

    public NotificationController(NotificationService notificationService, AuthService authService) {
        this.notificationService = notificationService;
        this.authService = authService;
    }

    private User authenticatedUser(String authorization) {
        // Notification endpoints intentionally accept bearer tokens only. Identity headers are user supplied.
        User user = authService.resolveUser(authorization, null, null);
        if (user == null) throw new SecurityException("Authentication required.");
        return user;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationDTO>>> list(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return ResponseEntity.ok(ApiResponse.success("Notifications loaded.", notificationService.listFor(authenticatedUser(authorization))));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<UnreadCountDTO>> unreadCount(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        long count = notificationService.unreadCount(authenticatedUser(authorization));
        return ResponseEntity.ok(ApiResponse.success("Unread count loaded.", new UnreadCountDTO(count)));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<NotificationDTO>> markRead(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read.",
                notificationService.markRead(id, authenticatedUser(authorization))));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<UnreadCountDTO>> markAllRead(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        User user = authenticatedUser(authorization);
        notificationService.markAllRead(user);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read.", new UnreadCountDTO(notificationService.unreadCount(user))));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(ex.getMessage()));
    }
}
