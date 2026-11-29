package com.furniture.controller;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.furniture.dto.CreateProjectRequest;
import com.furniture.dto.ProjectSummaryResponse;
import com.furniture.entity.Project;
import com.furniture.service.ProjectService;

import jakarta.validation.Valid;

@RestController
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping("/api/projects")
    public Project createProject(@Valid @RequestBody CreateProjectRequest request) {
        return projectService.createProject(request);
    }

    @PatchMapping("/api/projects/{id}/status")
    public Project updateProjectStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        return projectService.updateProjectStatus(id, request.get("projectStatus"));
    }

    @GetMapping("/api/projects")
    public List<Project> getAllProject() {
        return projectService.getAllProject();
    }

    @GetMapping("/api/projects/{id}")
    public Project getProjectById(@PathVariable Long id) {
        return projectService.getProjectById(id);
    }

    @GetMapping("/api/projects/my")
    public List<ProjectSummaryResponse> getMyProjects(Authentication authentication) {
        return projectService.getMyProjects(authentication.getName());
    }
}
