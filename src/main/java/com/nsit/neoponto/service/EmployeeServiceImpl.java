package com.nsit.neoponto.service;

import com.nsit.neoponto.model.Employee;
import com.nsit.neoponto.model.TimeRecord;
import com.nsit.neoponto.repository.EmployeeRepository;
import com.nsit.neoponto.repository.TimeRecordRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServiceImpl implements EmployeeService, UserDetailsService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final TimeRecordRepository timeRecordRepository;

    @Autowired
    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               PasswordEncoder passwordEncoder,
                               TimeRecordRepository timeRecordRepository) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.timeRecordRepository = timeRecordRepository;

    }

    @Override
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    @Override
    public Optional<Employee> findById(Long id) {
        return employeeRepository.findById(id);
    }

    @Override
    public Optional<Employee> findByEmail(String email){
        return employeeRepository.findByEmail(email);
    }

    @Override
    public Employee save(Employee employee) {
        if (employee.getId() != null) {
            Employee original = employeeRepository.findById(employee.getId())
                    .orElseThrow(() -> new RuntimeException("Employee not found, ID: " + employee.getId()));
            employee.setPassword(original.getPassword());
            employee.setDefaultPassword(original.isDefaultPassword());
        } else {
            String encryptedPassword = passwordEncoder.encode("neo2025");
            employee.setPassword(encryptedPassword);
            employee.setDefaultPassword(true);
        }
        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Employee employeeToDelete = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found, ID: " +id));

        if ("admin@neoponto.com".equals(employeeToDelete.getEmail())){
            throw new RuntimeException("Deleting the Master Administrator is not allowed.");
        }

        List<TimeRecord> records = timeRecordRepository.findAllByEmployeeIdOrderByDateDesc(id);
        if (!records.isEmpty()){
            timeRecordRepository.deleteAll(records);
        }
        employeeRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void updatePassword(String email, String newPassword) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        employee.setPassword(passwordEncoder.encode(newPassword));
        employee.setDefaultPassword(false);
        employeeRepository.save(employee);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return employeeRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found with email: " + email));
    }
}