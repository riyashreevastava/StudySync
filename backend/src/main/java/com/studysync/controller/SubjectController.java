package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.service.AuthService;
import com.studysync.service.SubjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController extends AcademicControllerSupport {
    private final SubjectService service;
    public SubjectController(SubjectService service, AuthService auth) { super(auth); this.service = service; }
    @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestHeader(value="Authorization", required=false) String auth) { return ResponseEntity.ok(ApiResponse.success("Subjects loaded.", service.list(authenticatedUser(auth)))); }
    @PostMapping public ResponseEntity<ApiResponse<?>> create(@RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody SubjectRequestDTO req) { return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Subject created.", service.create(authenticatedUser(auth), req))); }
    @PutMapping("/{id}") public ResponseEntity<ApiResponse<?>> update(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody SubjectRequestDTO req) { return ResponseEntity.ok(ApiResponse.success("Subject updated.", service.update(id, authenticatedUser(auth), req))); }
    @DeleteMapping("/{id}") public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth) { service.delete(id, authenticatedUser(auth)); return ResponseEntity.ok(ApiResponse.success("Subject deleted.", null)); }
}
