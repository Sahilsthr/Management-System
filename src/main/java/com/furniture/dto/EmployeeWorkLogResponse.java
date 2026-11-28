package com.furniture.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record EmployeeWorkLogResponse(Long id, String employeeName, String employeeCode,
        String projectName, String siteName, String description, Integer progressPercent,
        BigDecimal hoursWorked, List<String> photos, LocalDateTime createdAt,
        String reviewStatus, String adminRemarks, LocalDateTime reviewedAt, String reviewedBy) {}