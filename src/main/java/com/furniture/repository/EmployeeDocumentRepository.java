package com.furniture.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.furniture.entity.EmployeeDocument;
public interface EmployeeDocumentRepository extends JpaRepository<EmployeeDocument,Long>{
 List<EmployeeDocument> findByEmployeeIdOrderByUploadedAtDesc(Long employeeId);
 List<EmployeeDocument> findAllByOrderByUploadedAtDesc();
}