package com.nsit.neoponto.service;

import com.nsit.neoponto.model.Employee;
import java.util.List;
import java.util.Optional;


public interface EmployeeService {

    List<Employee> findAll();

    Optional<Employee> findById(Long id);

    Optional<Employee> findByEmail(String email);

    Employee save(Employee employee);

    void deleteById(Long id);

    void updatePassword(String email, String newPassword);
}