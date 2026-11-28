package com.furniture.service;

import java.util.Base64;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.furniture.dto.*;
import com.furniture.entity.*;
import com.furniture.exception.BadRequestException;
import com.furniture.exception.ResourceNotFoundException;
import com.furniture.repository.*;

@Service
public class EmployeeWorkLogService {
    private static final Pattern IMAGE_DATA = Pattern.compile("^data:image/(jpeg|png|webp);base64,[A-Za-z0-9+/=]+$");
    private final EmployeeWorkLogRepository logRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ProjectEmployeeRepository projectEmployeeRepository;
    private final ObjectMapper objectMapper;

    public EmployeeWorkLogService(EmployeeWorkLogRepository logRepository, EmployeeRepository employeeRepository,
            UserRepository userRepository, ProjectRepository projectRepository,
            ProjectEmployeeRepository projectEmployeeRepository, ObjectMapper objectMapper) {
        this.logRepository=logRepository; this.employeeRepository=employeeRepository; this.userRepository=userRepository;
        this.projectRepository=projectRepository; this.projectEmployeeRepository=projectEmployeeRepository;
        this.objectMapper=objectMapper;
    }
    private Employee employeeFor(String email) {
        User user=userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(()->new ResourceNotFoundException("User not found"));
        return employeeRepository.findByUser_Id(user.getId())
            .orElseThrow(()->new ResourceNotFoundException("Employee profile not found"));
    }
    @Transactional
    public EmployeeWorkLogResponse create(String email, CreateEmployeeWorkLogRequest request) {
        Employee employee=employeeFor(email);
        if(request.getPhotos()==null || request.getPhotos().isEmpty() || request.getPhotos().size()>5)
            throw new BadRequestException("Upload between 1 and 5 work photos");
        for(String photo:request.getPhotos()) {
            if(photo==null || !IMAGE_DATA.matcher(photo).matches())
                throw new BadRequestException("Only JPG, PNG or WEBP images are allowed");
            String encoded=photo.substring(photo.indexOf(',')+1);
            try {
                if(Base64.getDecoder().decode(encoded).length > 1_500_000)
                    throw new BadRequestException("Each photo must be 1.5 MB or smaller");
            } catch(IllegalArgumentException ex) {
                throw new BadRequestException("Invalid image data");
            }
        }
        Project project=null;
        if(request.getProjectId()!=null) {
            project=projectRepository.findById(request.getProjectId())
                .orElseThrow(()->new ResourceNotFoundException("Project not found"));
            if(!projectEmployeeRepository.existsByProjectIdAndEmployeeId(project.getId(),employee.getId()))
                throw new BadRequestException("You can only submit work for your assigned projects");
        }
        EmployeeWorkLog log=new EmployeeWorkLog();
        log.setEmployee(employee); log.setProject(project);
        log.setDescription(request.getDescription().trim());
        log.setProgressPercent(request.getProgressPercent());
        log.setHoursWorked(request.getHoursWorked());
        log.setSiteName(request.getSiteName()==null?null:request.getSiteName().trim());
        try { log.setPhotosJson(objectMapper.writeValueAsString(request.getPhotos())); }
        catch(Exception ex) { throw new BadRequestException("Unable to process photos"); }
        return map(logRepository.save(log));
    }
    @Transactional(readOnly=true)
    public List<EmployeeWorkLogResponse> mine(String email) {
        return logRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeFor(email).getId()).stream().map(this::map).toList();
    }
    @Transactional(readOnly=true)
    public List<EmployeeWorkLogResponse> all() {
        return logRepository.findAllByOrderByCreatedAtDesc().stream().map(this::map).toList();
    }
    private EmployeeWorkLogResponse map(EmployeeWorkLog log) {
        List<String> photos;
        try { photos=log.getPhotosJson()==null?List.of():objectMapper.readValue(log.getPhotosJson(),new TypeReference<List<String>>(){}); }
        catch(Exception ex) { photos=List.of(); }
        Employee e=log.getEmployee();
        return new EmployeeWorkLogResponse(log.getId(),e.getUser().getName(),e.getEmployeeCode(),
            log.getProject()==null?null:log.getProject().getProjectName(),log.getSiteName(),
            log.getDescription(),log.getProgressPercent(),log.getHoursWorked(),photos,log.getCreatedAt());
    }
}