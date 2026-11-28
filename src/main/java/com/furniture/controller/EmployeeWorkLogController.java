package com.furniture.controller;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.furniture.dto.*;
import com.furniture.service.EmployeeWorkLogService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/work-logs")
public class EmployeeWorkLogController {
    private final EmployeeWorkLogService service;
    public EmployeeWorkLogController(EmployeeWorkLogService service){this.service=service;}
    @PostMapping("/me")
    public EmployeeWorkLogResponse create(@Valid @RequestBody CreateEmployeeWorkLogRequest request, Authentication auth){
        return service.create(auth.getName(),request);
    }
    @GetMapping("/me")
    public List<EmployeeWorkLogResponse> mine(Authentication auth){return service.mine(auth.getName());}
    @GetMapping
    public List<EmployeeWorkLogResponse> all(){return service.all();}
    @PatchMapping("/{id}/review")
    public EmployeeWorkLogResponse review(@PathVariable Long id,
            @RequestBody ReviewEmployeeWorkLogRequest request, Authentication auth) {
        return service.review(id,auth.getName(),request);
    }
}