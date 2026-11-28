package com.furniture.dto;
import java.time.LocalDateTime;
public record EmployeeDocumentResponse(Long id,Long employeeId,String employeeName,String employeeCode,
 String documentType,String fileName,String contentType,String fileData,String reviewStatus,
 String adminRemarks,LocalDateTime uploadedAt,LocalDateTime reviewedAt,String reviewedBy){}