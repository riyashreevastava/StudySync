package com.studysync.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ReportDataDTO(String type, LocalDate from, LocalDate to, Map<String, String> summary,
                            List<Map<String, Object>> rows) {}
