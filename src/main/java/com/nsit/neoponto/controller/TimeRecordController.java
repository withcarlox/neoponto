package com.nsit.neoponto.controller;

import com.nsit.neoponto.model.Employee;
import com.nsit.neoponto.service.EmployeeService;
import com.nsit.neoponto.service.TimeRecordService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class TimeRecordController {

    private final EmployeeService employeeService;
    private final TimeRecordService timeRecordService;

    @Autowired
    public TimeRecordController(EmployeeService employeeService, TimeRecordService timeRecordService) {
        this.employeeService = employeeService;
        this.timeRecordService = timeRecordService;
    }

    @GetMapping("/")
    public String showHomePage(Model model, Authentication authentication) {
        String email = authentication.getName();

        Employee currentEmployee = employeeService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        model.addAttribute("userName", currentEmployee.getName());
        model.addAttribute("currentUserId", currentEmployee.getId());

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"));

        List<Employee> employeesForDropdown;
        if (isAdmin) {
            employeesForDropdown = employeeService.findAll();
        } else {
            employeesForDropdown = List.of(currentEmployee);
        }
        model.addAttribute("employees", employeesForDropdown);
        return "index";
    }

    @PostMapping("/clock-in")
    public String clockIn(@RequestParam("employeeId") Long employeeId,
                          RedirectAttributes redirectAttributes,
                          Authentication authentication) {

        try {
            String loggedInUserEmail = authentication.getName();
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"));

            if (!isAdmin) {
                Employee loggedInEmployee = employeeService.findByEmail(loggedInUserEmail)
                        .orElseThrow(() -> new RuntimeException("Logged in user not found"));
                if (!loggedInEmployee.getId().equals(employeeId)){
                    throw new AccessDeniedException("Access denied: You can only clock in for yourself.");
                }
            }
            timeRecordService.clockInOrOut(employeeId);
            redirectAttributes.addFlashAttribute("success", "Clock-in registered successfully!");

        } catch (AccessDeniedException | IllegalStateException e) { // [MODIFICADO]
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "An unexpected error occurred.");
        }
        return "redirect:/";
    }
}