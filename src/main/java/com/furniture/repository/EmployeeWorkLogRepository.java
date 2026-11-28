package com.furniture.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.furniture.entity.EmployeeWorkLog;

public interface EmployeeWorkLogRepository extends JpaRepository<EmployeeWorkLog, Long> {
    List<EmployeeWorkLog> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
    List<EmployeeWorkLog> findAllByOrderByCreatedAtDesc();
}