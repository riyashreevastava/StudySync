package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.service.AuthService;
import com.studysync.service.StudySessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/study-sessions")
public class StudySessionController extends AcademicControllerSupport {
    private final StudySessionService service;
    public StudySessionController(StudySessionService service, AuthService auth) { super(auth); this.service = service; }
    @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestHeader(value="Authorization", required=false) String auth) { return ResponseEntity.ok(ApiResponse.success("Study sessions loaded.", service.list(authenticatedUser(auth)))); }
    @PostMapping("/start") public ResponseEntity<ApiResponse<?>> start(@RequestHeader(value="Authorization", required=false) String auth, @RequestBody(required=false) StudySessionStartDTO req) { return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Study session started.", service.start(authenticatedUser(auth), req == null ? null : req.subjectId()))); }
    @PostMapping("/{id}/pause") public ResponseEntity<ApiResponse<?>> pause(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth) { return ResponseEntity.ok(ApiResponse.success("Study session paused.", service.pause(id, authenticatedUser(auth)))); }
    @PostMapping("/{id}/resume") public ResponseEntity<ApiResponse<?>> resume(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth) { return ResponseEntity.ok(ApiResponse.success("Study session resumed.", service.resume(id, authenticatedUser(auth)))); }
    @PostMapping("/{id}/stop") public ResponseEntity<ApiResponse<?>> stop(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth) { return ResponseEntity.ok(ApiResponse.success("Study session saved.", service.stop(id, authenticatedUser(auth)))); }
}
