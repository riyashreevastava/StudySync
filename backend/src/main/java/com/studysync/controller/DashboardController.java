package com.studysync.controller;

import com.studysync.dto.ApiResponse;
import com.studysync.service.AuthService;
import com.studysync.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController extends AcademicControllerSupport {
    private final DashboardService service;
    public DashboardController(DashboardService service, AuthService auth) { super(auth); this.service = service; }
    @GetMapping public ResponseEntity<ApiResponse<?>> get(@RequestHeader(value="Authorization", required=false) String auth) {
        return ResponseEntity.ok(ApiResponse.success("Dashboard data loaded.", service.get(authenticatedUser(auth))));
    }
}
