package com.wipro.ems.controller;

import com.wipro.ems.entity.Employee;
import com.wipro.ems.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeRepository employeeRepository;

    public EmployeeController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR','EMPLOYEE')")
    public Page<Employee> list(@RequestParam(defaultValue = "") String q,
                               @RequestParam(defaultValue = "") String dept,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "5") int size) {
        return employeeRepository.findByNameContainingIgnoreCaseAndDepartmentContainingIgnoreCase(
                q, dept, PageRequest.of(page, size, Sort.by("id").descending()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public Employee create(@RequestBody Employee employee) {
        return employeeRepository.save(employee);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public Employee update(@PathVariable Long id, @RequestBody Employee payload) {
        Employee employee = employeeRepository.findById(id).orElseThrow();
        employee.setName(payload.getName());
        employee.setEmail(payload.getEmail());
        employee.setDepartment(payload.getDepartment());
        employee.setDesignation(payload.getDesignation());
        return employeeRepository.save(employee);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        employeeRepository.deleteById(id);
    }
}
