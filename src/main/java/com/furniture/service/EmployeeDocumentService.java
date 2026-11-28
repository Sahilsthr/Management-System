package com.furniture.service;

import java.util.Base64;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.furniture.dto.*;
import com.furniture.entity.*;
import com.furniture.exception.*;
import com.furniture.repository.*;

@Service
public class EmployeeDocumentService {
    private final EmployeeDocumentRepository docs;
    private final EmployeeRepository employees;
    private final UserRepository users;

    public EmployeeDocumentService(EmployeeDocumentRepository d, EmployeeRepository e, UserRepository u) {
        docs = d;
        employees = e;
        users = u;
    }

    private Employee employee(String email) {
        User u = users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return employees.findByUser_Id(u.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));
    }

    @Transactional
    public EmployeeDocumentResponse upload(String email, EmployeeDocumentRequest r) {
        Employee e = employee(email);
        String type = r.getContentType().trim().toLowerCase();
        if (!List.of("application/pdf", "image/jpeg", "image/png").contains(type)) {
            throw new BadRequestException("Only PDF, JPG and PNG documents are allowed");
        }

        String data = r.getFileData().trim();
        if (data.startsWith("data:")) {
            int comma = data.indexOf(',');
            if (comma < 0) throw new BadRequestException("Invalid document data");
            String header = data.substring(0, comma).toLowerCase();
            if (!header.equals("data:" + type + ";base64")) {
                throw new BadRequestException("File content type does not match");
            }
            data = data.substring(comma + 1);
        }

        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(data);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid document data");
        }
        if (bytes.length == 0 || bytes.length > 2_000_000) {
            throw new BadRequestException("Document must be 2 MB or smaller");
        }
        if (!matchesSignature(type, bytes)) {
            throw new BadRequestException("The file contents do not match the selected PDF, JPG or PNG type");
        }

        EmployeeDocument d = new EmployeeDocument();
        d.setEmployee(e);
        d.setDocumentType(r.getDocumentType().trim());
        d.setFileName(r.getFileName().trim());
        d.setContentType(type);
        d.setFileData(Base64.getEncoder().encodeToString(bytes));
        d.setReviewStatus("PENDING");
        return map(docs.save(d));
    }

    private boolean matchesSignature(String type, byte[] b) {
        if ("application/pdf".equals(type)) {
            return b.length >= 5 && b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F' && b[4] == '-';
        }
        if ("image/jpeg".equals(type)) {
            return b.length >= 3 && (b[0] & 0xff) == 0xff && (b[1] & 0xff) == 0xd8 && (b[2] & 0xff) == 0xff;
        }
        if ("image/png".equals(type)) {
            return b.length >= 8 && (b[0] & 0xff) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                    && b[4] == 0x0d && b[5] == 0x0a && b[6] == 0x1a && b[7] == 0x0a;
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<EmployeeDocumentResponse> mine(String email) {
        return docs.findByEmployeeIdOrderByUploadedAtDesc(employee(email).getId()).stream().map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeDocumentResponse> all() {
        return docs.findAllByOrderByUploadedAtDesc().stream().map(this::map).toList();
    }

    @Transactional
    public EmployeeDocumentResponse review(Long id, String email, ReviewEmployeeDocumentRequest r) {
        String status = r.getStatus() == null ? "" : r.getStatus().trim().toUpperCase();
        if (!List.of("APPROVED", "REJECTED").contains(status)) {
            throw new BadRequestException("Status must be APPROVED or REJECTED");
        }
        String remarks = r.getRemarks() == null ? "" : r.getRemarks().trim();
        if (status.equals("REJECTED") && remarks.isBlank()) {
            throw new BadRequestException("A remark is required when rejecting a document");
        }
        if (remarks.length() > 1000) throw new BadRequestException("Remarks must be 1000 characters or fewer");

        EmployeeDocument d = docs.findById(id).orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        User admin = users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResourceNotFoundException("Admin not found"));
        d.setReviewStatus(status);
        d.setAdminRemarks(remarks.isBlank() ? null : remarks);
        d.setReviewedAt(LocalDateTime.now());
        d.setReviewedBy(admin.getName());
        return map(docs.save(d));
    }

    private EmployeeDocumentResponse map(EmployeeDocument d) {
        Employee e = d.getEmployee();
        return new EmployeeDocumentResponse(d.getId(), e.getId(), e.getUser().getName(), e.getEmployeeCode(),
                d.getDocumentType(), d.getFileName(), d.getContentType(), d.getFileData(), d.getReviewStatus(),
                d.getAdminRemarks(), d.getUploadedAt(), d.getReviewedAt(), d.getReviewedBy());
    }
}