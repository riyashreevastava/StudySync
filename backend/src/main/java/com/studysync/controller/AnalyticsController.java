package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.service.AuthService;
import com.studysync.service.AnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController extends AcademicControllerSupport {
    private final AnalyticsService analytics;
    public AnalyticsController(AuthService auth, AnalyticsService analytics) { super(auth); this.analytics = analytics; }
    @GetMapping public ApiResponse<AnalyticsDTO> get(@RequestHeader(value="Authorization", required=false) String auth, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to, @RequestParam(required=false) Long subjectId) { return ApiResponse.success("Analytics loaded.", analytics.get(authenticatedUser(auth), from, to, subjectId)); }
}
