package com.furniture.controller;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.furniture.dto.*;
import com.furniture.service.EmployeeService;
import jakarta.validation.Valid;
@RestController
public class EmployeeController {
 private final EmployeeService employeeService;
 public EmployeeController(EmployeeService s){employeeService=s;}
 @PostMapping("/api/employees") public EmployeeResponse createEmployee(@Valid @RequestBody CreateEmployeeRequest request){return employeeService.createEmployee(request);}
 @GetMapping("/api/employees") public List<EmployeeResponse> getAllEmployees(){return employeeService.getAllEmployee();}
 @GetMapping("/api/employees/me") public EmployeeResponse getMyProfile(Authentication auth){return employeeService.getMyProfile(auth.getName());}
 @PutMapping("/api/employees/me") public EmployeeResponse updateMyProfile(@Valid @RequestBody UpdateEmployeeProfileRequest request,Authentication auth){return employeeService.updateMyProfile(auth.getName(),request);}
 @GetMapping("/api/employees/{id}") public EmployeeResponse getEmployeeById(@PathVariable Long id){return employeeService.getEmployeeById(id);}
}