package com.furniture.service;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.furniture.dto.*;
import com.furniture.entity.*;
import com.furniture.exception.*;
import com.furniture.repository.*;
@Service
public class EmployeeService {
 private final EmployeeRepository employeeRepository; private final UserRepository userRepository;
 public EmployeeService(EmployeeRepository e,UserRepository u){employeeRepository=e;userRepository=u;}
 @Transactional public EmployeeResponse createEmployee(CreateEmployeeRequest request){
  User user=userRepository.findById(request.getUserId()).orElseThrow(()->new ResourceNotFoundException("User not found with id "+request.getUserId()));
  if(user.getRole()!=Role.EMPLOYEE)throw new BadRequestException("Employee profile can only be assigned to EMPLOYEE users");
  if(employeeRepository.existsByUserId(user.getId()))throw new DuplicateResourceException("Employee already exists for this user");
  String code=request.getEmployeeCode().trim();if(employeeRepository.existsByEmployeeCode(code))throw new DuplicateResourceException("Employee code already exists");
  Employee e=new Employee();e.setEmployeeCode(code);e.setDesignation(request.getDesignation().trim());e.setJoiningDate(request.getJoiningDate());e.setUser(user);
  return mapToResponse(employeeRepository.save(e));
 }
 @Transactional(readOnly=true) public List<EmployeeResponse> getAllEmployee(){return employeeRepository.findAll().stream().map(this::mapToResponse).toList();}
 @Transactional(readOnly=true) public EmployeeResponse getEmployeeById(Long id){return mapToResponse(employeeRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Employee not found with id "+id)));}
 @Transactional(readOnly=true) public EmployeeResponse getMyProfile(String email){return mapToResponse(employeeFor(email));}
 @Transactional public EmployeeResponse updateMyProfile(String email,UpdateEmployeeProfileRequest request){
  Employee e=employeeFor(email);User u=e.getUser();u.setName(request.getName().trim());u.setPhone(request.getPhone()==null?null:request.getPhone().trim());e.setDesignation(request.getDesignation().trim());userRepository.save(u);return mapToResponse(employeeRepository.save(e));
 }
 private Employee employeeFor(String email){User u=userRepository.findByEmailIgnoreCase(email).orElseThrow(()->new ResourceNotFoundException("User not found"));return employeeRepository.findByUser_Id(u.getId()).orElseThrow(()->new ResourceNotFoundException("Employee profile not found"));}
 private EmployeeResponse mapToResponse(Employee e){return new EmployeeResponse(e.getId(),e.getEmployeeCode(),e.getDesignation(),e.getJoiningDate(),e.getUser().getName(),e.getUser().getEmail());}
}