package com.nsit.neoponto.service;

import com.nsit.neoponto.model.Employee;
import com.nsit.neoponto.model.Role;
import com.nsit.neoponto.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        String adminEmail = "admin@neoponto.com";

        if (employeeRepository.findByEmail(adminEmail).isEmpty()){
            Employee admin = new Employee();

            admin.setName("Master Admin");
            admin.setRegistration("NEO-001");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode("administrator"));
            admin.setRole(Role.ROLE_ADMIN);
            admin.setDefaultPassword(false);

            employeeRepository.save(admin);

            System.out.println(">>> MASTER ADMIN USER 'admin@neoponto.com' CREATED SUCCESSFULLY <<<");
        }
    }
}