package com.studysync.controller;

import com.studysync.dto.*;
import com.studysync.service.AuthService;
import com.studysync.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportsController extends AcademicControllerSupport {
    private final ReportService reports;
    public ReportsController(AuthService auth, ReportService reports) { super(auth); this.reports = reports; }
    private LocalDate[] dates(LocalDate from, LocalDate to) { LocalDate end = to == null ? LocalDate.now() : to; return new LocalDate[]{from == null ? end.minusDays(29) : from, end}; }
    @GetMapping("/data") public ApiResponse<ReportDataDTO> data(@RequestHeader(value="Authorization", required=false) String auth, @RequestParam(defaultValue="SUMMARY") String type, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to, @RequestParam(required=false) Long subjectId) { LocalDate[] d=dates(from,to); return ApiResponse.success("Report generated.", reports.generate(authenticatedUser(auth),type,d[0],d[1],subjectId)); }
    @GetMapping("/export") public ResponseEntity<byte[]> export(@RequestHeader(value="Authorization", required=false) String auth, @RequestParam(defaultValue="SUMMARY") String type, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from, @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to, @RequestParam(required=false) Long subjectId) { LocalDate[] d=dates(from,to); ReportDataDTO report=reports.generate(authenticatedUser(auth),type,d[0],d[1],subjectId); return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=studysync-"+report.type().toLowerCase()+"-report.csv").body(reports.toCsv(report)); }
}
