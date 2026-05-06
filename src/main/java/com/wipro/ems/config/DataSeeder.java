package com.wipro.ems.config;

import com.wipro.ems.entity.Employee;
import com.wipro.ems.entity.Role;
import com.wipro.ems.entity.User;
import com.wipro.ems.repository.EmployeeRepository;
import com.wipro.ems.repository.UserRepository;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedData(UserRepository userRepository, EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRoles(Set.of(Role.ROLE_ADMIN));

                User hr = new User();
                hr.setUsername("hr");
                hr.setPassword(passwordEncoder.encode("hr123"));
                hr.setRoles(Set.of(Role.ROLE_HR));

                User employeeUser = new User();
                employeeUser.setUsername("employee");
                employeeUser.setPassword(passwordEncoder.encode("emp123"));
                employeeUser.setRoles(Set.of(Role.ROLE_EMPLOYEE));

                userRepository.save(admin);
                userRepository.save(hr);
                userRepository.save(employeeUser);
            }

            if (employeeRepository.count() == 0) {
                for (int i = 1; i <= 20; i++) {
                    Employee employee = new Employee();
                    employee.setName("Employee " + i);
                    employee.setEmail("employee" + i + "@corp.com");
                    employee.setDepartment(i % 2 == 0 ? "Engineering" : "HR");
                    employee.setDesignation(i % 2 == 0 ? "Developer" : "Executive");
                    employeeRepository.save(employee);
                }
            }
        };
    }
}
