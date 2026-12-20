package com.studysync.controller;

import com.studysync.dto.ApiResponse;
import com.studysync.dto.ResumeDTO;
import com.studysync.dto.ResumeSummaryDTO;
import com.studysync.exception.ResumeAccessDeniedException;
import com.studysync.model.User;
import com.studysync.service.AuthService;
import com.studysync.service.PdfResumeService;
import com.studysync.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final AuthService authService;
    private final PdfResumeService pdfResumeService;

    public ResumeController(ResumeService resumeService, AuthService authService, PdfResumeService pdfResumeService) {
        this.resumeService = resumeService;
        this.authService = authService;
        this.pdfResumeService = pdfResumeService;
    }

    private User resolveAuthenticatedUser(String authHeader, String emailHeader, String studentIdHeader) {
        // Never trust identity headers for resume ownership; authenticate from the bearer token only.
        User user = authService.resolveUser(authHeader, null, null);
        if (user == null) {
            throw new SecurityException("Authentication required.");
        }
        return user;
    }

    /**
     * 1. List all resumes owned by the authenticated user.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ResumeSummaryDTO>>> getMyResumes(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        List<ResumeSummaryDTO> list = resumeService.getResumesForUser(student);
        return ResponseEntity.ok(ApiResponse.success("Resumes retrieved successfully", list));
    }

    /**
     * Generate an in-memory ResumeDTO populated from the authenticated student's profile.
     */
    @GetMapping("/from-profile")
    public ResponseEntity<ApiResponse<ResumeDTO>> getResumeFromProfile(
            @RequestParam(value = "template", required = false, defaultValue = "modern-blue") String template,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        ResumeDTO resume = resumeService.createResumeFromProfile(student, template);
        return ResponseEntity.ok(ApiResponse.success("Resume populated from profile successfully", resume));
    }

    /**
     * 2. Fetch single resume details by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResumeDTO>> getResumeById(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        ResumeDTO resume = resumeService.getResumeById(id, student);
        return ResponseEntity.ok(ApiResponse.success("Resume fetched successfully", resume));
    }

    /**
     * 3. Create a new resume.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ResumeDTO>> createResume(
            @Valid @RequestBody ResumeDTO req,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        ResumeDTO created = resumeService.createResume(req, student);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Resume created successfully", created));
    }

    /**
     * 4. Update an existing resume.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResumeDTO>> updateResume(
            @PathVariable Long id,
            @Valid @RequestBody ResumeDTO req,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        ResumeDTO updated = resumeService.updateResume(id, req, student);
        return ResponseEntity.ok(ApiResponse.success("Resume updated successfully", updated));
    }

    /**
     * 5. Duplicate an existing resume.
     */
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<ApiResponse<ResumeDTO>> duplicateResume(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        ResumeDTO cloned = resumeService.duplicateResume(id, student);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Resume duplicated successfully", cloned));
    }

    /**
     * 6. Delete a resume.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteResume(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        resumeService.deleteResume(id, student);
        return ResponseEntity.ok(ApiResponse.success("Resume deleted successfully", null));
    }

    /**
     * 7. Export resume as downloadable PDF.
     */
    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> exportResumePdf(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-Student-Email", required = false) String emailHeader,
            @RequestHeader(value = "X-Student-Id", required = false) String studentIdHeader
    ) {
        User student = resolveAuthenticatedUser(authHeader, emailHeader, studentIdHeader);
        ResumeDTO resume = resumeService.getResumeById(id, student);
        byte[] pdfBytes = pdfResumeService.generateResumePdf(resume);

        String safeTitle = resume.getTitle() != null ? resume.getTitle().replaceAll("[^a-zA-Z0-9.-]", "_") : "Resume";
        String filename = safeTitle + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiResponse<Void>> handleSecurityException(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(ResumeAccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(ResumeAccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFoundException(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(msg));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Server error: " + ex.getMessage()));
    }
}
