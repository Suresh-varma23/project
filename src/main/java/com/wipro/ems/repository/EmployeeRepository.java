package com.wipro.ems.repository;

import com.wipro.ems.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Page<Employee> findByNameContainingIgnoreCaseAndDepartmentContainingIgnoreCase(String name, String department, Pageable pageable);
}
