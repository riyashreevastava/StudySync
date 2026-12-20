package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.service.AuthService;
import com.studysync.service.StudyTaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController extends AcademicControllerSupport {
    private final StudyTaskService service;
    public TaskController(StudyTaskService service, AuthService auth) { super(auth); this.service = service; }
    @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestHeader(value="Authorization", required=false) String auth) { return ResponseEntity.ok(ApiResponse.success("Tasks loaded.", service.list(authenticatedUser(auth)))); }
    @PostMapping public ResponseEntity<ApiResponse<?>> create(@RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody TaskRequestDTO req) { return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Task created.", service.create(authenticatedUser(auth), req))); }
    @PutMapping("/{id}") public ResponseEntity<ApiResponse<?>> update(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth, @Valid @RequestBody TaskRequestDTO req) { return ResponseEntity.ok(ApiResponse.success("Task updated.", service.update(id, authenticatedUser(auth), req))); }
    @PatchMapping("/{id}/status") public ResponseEntity<ApiResponse<?>> status(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth, @RequestBody Map<String,String> req) { return ResponseEntity.ok(ApiResponse.success("Task status updated.", service.updateStatus(id, authenticatedUser(auth), req.get("status")))); }
    @DeleteMapping("/{id}") public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, @RequestHeader(value="Authorization", required=false) String auth) { service.delete(id, authenticatedUser(auth)); return ResponseEntity.ok(ApiResponse.success("Task deleted.", null)); }
}
