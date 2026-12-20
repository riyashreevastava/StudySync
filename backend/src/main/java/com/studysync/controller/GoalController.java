package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.service.AuthService;
import com.studysync.service.StudyGoalService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/api/goals")
public class GoalController extends AcademicControllerSupport {
    private final StudyGoalService service;
    public GoalController(StudyGoalService service, AuthService auth) { super(auth); this.service = service; }
    @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestHeader(value="Authorization", required=false) String auth) { return ResponseEntity.ok(ApiResponse.success("Goals loaded.", service.list(authenticatedUser(auth)))); }
    @PostMapping public ResponseEntity<ApiResponse<?>> create(@RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody GoalRequestDTO req) { return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Goal created.", service.create(authenticatedUser(auth), req))); }
    @PutMapping("/{id}") public ResponseEntity<ApiResponse<?>> update(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody GoalRequestDTO req) { return ResponseEntity.ok(ApiResponse.success("Goal updated.", service.update(id, authenticatedUser(auth), req))); }
    @PatchMapping("/{id}/progress") public ResponseEntity<ApiResponse<?>> progress(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth, @RequestParam @Min(0) @Max(100) Integer value) { return ResponseEntity.ok(ApiResponse.success("Goal progress updated.", service.progress(id, authenticatedUser(auth), value))); }
    @PatchMapping("/{id}/complete") public ResponseEntity<ApiResponse<?>> complete(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth) { return ResponseEntity.ok(ApiResponse.success("Goal completed.", service.complete(id, authenticatedUser(auth)))); }
    @DeleteMapping("/{id}") public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth) { service.delete(id, authenticatedUser(auth)); return ResponseEntity.ok(ApiResponse.success("Goal deleted.", null)); }
}
