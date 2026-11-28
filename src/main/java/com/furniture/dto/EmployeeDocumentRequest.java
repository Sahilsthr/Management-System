package com.furniture.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmployeeDocumentRequest {
    @NotBlank @Size(max = 120)
    private String documentType;

    @NotBlank @Size(max = 255)
    private String fileName;

    @NotBlank @Size(max = 40)
    private String contentType;

    @NotBlank @Size(max = 2_800_000)
    private String fileData;

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String v) { documentType = v; }
    public String getFileName() { return fileName; }
    public void setFileName(String v) { fileName = v; }
    public String getContentType() { return contentType; }
    public void setContentType(String v) { contentType = v; }
    public String getFileData() { return fileData; }
    public void setFileData(String v) { fileData = v; }
}