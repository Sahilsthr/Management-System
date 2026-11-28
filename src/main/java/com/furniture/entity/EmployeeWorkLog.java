package com.furniture.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "employee_work_logs")
public class EmployeeWorkLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    @ManyToOne @JoinColumn(name = "project_id")
    private Project project;
    @Column(nullable = false, length = 2000)
    private String description;
    @Column(nullable = false)
    private Integer progressPercent;
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal hoursWorked;
    @Column(length = 255)
    private String siteName;
    @Lob @Column(columnDefinition = "LONGTEXT")
    private String photosJson;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false, length = 20)
    private String reviewStatus = "PENDING";
    @Column(length = 1000)
    private String adminRemarks;
    private LocalDateTime reviewedAt;
    @Column(length = 150)
    private String reviewedBy;

    public EmployeeWorkLog() {}
    @PrePersist public void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (reviewStatus == null) reviewStatus = "PENDING";
    }
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;}
    public Project getProject(){return project;} public void setProject(Project v){project=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public Integer getProgressPercent(){return progressPercent;} public void setProgressPercent(Integer v){progressPercent=v;}
    public BigDecimal getHoursWorked(){return hoursWorked;} public void setHoursWorked(BigDecimal v){hoursWorked=v;}
    public String getSiteName(){return siteName;} public void setSiteName(String v){siteName=v;}
    public String getPhotosJson(){return photosJson;} public void setPhotosJson(String v){photosJson=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public String getReviewStatus(){return reviewStatus;} public void setReviewStatus(String v){reviewStatus=v;}
    public String getAdminRemarks(){return adminRemarks;} public void setAdminRemarks(String v){adminRemarks=v;}
    public LocalDateTime getReviewedAt(){return reviewedAt;} public void setReviewedAt(LocalDateTime v){reviewedAt=v;}
    public String getReviewedBy(){return reviewedBy;} public void setReviewedBy(String v){reviewedBy=v;}
}