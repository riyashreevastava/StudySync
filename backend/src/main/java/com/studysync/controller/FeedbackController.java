package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.model.User;
import com.studysync.service.AuthService;
import com.studysync.service.FeedbackService;
import com.studysync.service.AdminAuthorizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController extends AcademicControllerSupport {
    private final FeedbackService feedback;
    private final AdminAuthorizationService adminAuthorization;
    public FeedbackController(AuthService auth, FeedbackService feedback, AdminAuthorizationService adminAuthorization) { super(auth); this.feedback=feedback; this.adminAuthorization=adminAuthorization; }
    @GetMapping public ApiResponse<List<FeedbackDTO>> mine(@RequestHeader(value="Authorization", required=false) String auth) { return ApiResponse.success("Feedback loaded.",feedback.listMine(authenticatedUser(auth))); }
    @PostMapping public ApiResponse<FeedbackDTO> submit(@RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody FeedbackRequestDTO body) { return ApiResponse.success("Feedback submitted.",feedback.submit(authenticatedUser(auth),body)); }
    @GetMapping("/admin") public ApiResponse<List<FeedbackDTO>> all(@RequestHeader(value="Authorization", required=false) String auth) { adminAuthorization.requireAdmin(auth); return ApiResponse.success("Feedback loaded.",feedback.listAll()); }
    @PatchMapping("/admin/{id}") public ApiResponse<FeedbackDTO> update(@RequestHeader(value="Authorization", required=false) String auth, @PathVariable Long id, @Valid @RequestBody FeedbackStatusRequestDTO body) { adminAuthorization.requireAdmin(auth); return ApiResponse.success("Feedback updated.",feedback.update(id,body)); }
}
