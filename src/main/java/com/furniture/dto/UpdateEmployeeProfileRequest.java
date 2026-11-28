package com.furniture.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public class UpdateEmployeeProfileRequest {
 @NotBlank @Size(max=100) private String name;
 @Size(max=30) private String phone;
 @NotBlank @Size(max=100) private String designation;
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getDesignation(){return designation;} public void setDesignation(String v){designation=v;}
}