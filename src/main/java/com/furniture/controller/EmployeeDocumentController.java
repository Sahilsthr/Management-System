package com.furniture.controller;
import java.util.List;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import com.furniture.dto.*;import com.furniture.service.EmployeeDocumentService;import jakarta.validation.Valid;
@RestController @RequestMapping("/api/employee-documents") public class EmployeeDocumentController{
 private final EmployeeDocumentService service;public EmployeeDocumentController(EmployeeDocumentService s){service=s;}
 @PostMapping("/me") public EmployeeDocumentResponse upload(@Valid @RequestBody EmployeeDocumentRequest r,Authentication a){return service.upload(a.getName(),r);}
 @GetMapping("/me") public List<EmployeeDocumentResponse> mine(Authentication a){return service.mine(a.getName());}
 @GetMapping public List<EmployeeDocumentResponse> all(){return service.all();}
 @PatchMapping("/{id}/review") public EmployeeDocumentResponse review(@PathVariable Long id,@RequestBody ReviewEmployeeDocumentRequest r,Authentication a){return service.review(id,a.getName(),r);}
}