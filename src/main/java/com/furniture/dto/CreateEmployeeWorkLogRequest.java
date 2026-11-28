package com.furniture.dto;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.constraints.*;

public class CreateEmployeeWorkLogRequest {
    @NotBlank @Size(max=2000) private String description;
    @NotNull @Min(0) @Max(100) private Integer progressPercent;
    @NotNull @DecimalMin("0.1") @DecimalMax("24.0") private BigDecimal hoursWorked;
    private Long projectId;
    @Size(max=255) private String siteName;
    @NotNull @Size(min=1, max=5) private List<@NotBlank String> photos;
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public Integer getProgressPercent(){return progressPercent;} public void setProgressPercent(Integer v){progressPercent=v;}
    public BigDecimal getHoursWorked(){return hoursWorked;} public void setHoursWorked(BigDecimal v){hoursWorked=v;}
    public Long getProjectId(){return projectId;} public void setProjectId(Long v){projectId=v;}
    public String getSiteName(){return siteName;} public void setSiteName(String v){siteName=v;}
    public List<String> getPhotos(){return photos;} public void setPhotos(List<String> v){photos=v;}
}