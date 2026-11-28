package com.furniture.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name="employee_documents")
public class EmployeeDocument {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="employee_id",nullable=false) private Employee employee;
 @Column(nullable=false,length=120) private String documentType;
 @Column(nullable=false,length=255) private String fileName;
 @Column(nullable=false,length=100) private String contentType;
 @Lob @Column(nullable=false,columnDefinition="LONGTEXT") private String fileData;
 @Column(nullable=false,length=20) private String reviewStatus="PENDING";
 @Column(length=1000) private String adminRemarks;
 private LocalDateTime uploadedAt;
 private LocalDateTime reviewedAt;
 @Column(length=150) private String reviewedBy;
 public EmployeeDocument(){}
 @PrePersist public void create(){if(uploadedAt==null)uploadedAt=LocalDateTime.now();if(reviewStatus==null)reviewStatus="PENDING";}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;}
 public String getDocumentType(){return documentType;} public void setDocumentType(String v){documentType=v;}
 public String getFileName(){return fileName;} public void setFileName(String v){fileName=v;}
 public String getContentType(){return contentType;} public void setContentType(String v){contentType=v;}
 public String getFileData(){return fileData;} public void setFileData(String v){fileData=v;}
 public String getReviewStatus(){return reviewStatus;} public void setReviewStatus(String v){reviewStatus=v;}
 public String getAdminRemarks(){return adminRemarks;} public void setAdminRemarks(String v){adminRemarks=v;}
 public LocalDateTime getUploadedAt(){return uploadedAt;} public void setUploadedAt(LocalDateTime v){uploadedAt=v;}
 public LocalDateTime getReviewedAt(){return reviewedAt;} public void setReviewedAt(LocalDateTime v){reviewedAt=v;}
 public String getReviewedBy(){return reviewedBy;} public void setReviewedBy(String v){reviewedBy=v;}
}