package com.nsit.neoponto.controller;

import com.nsit.neoponto.service.EmployeeService;
import com.nsit.neoponto.service.EmployeeServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final EmployeeService employeeService;

    @Autowired
    public AuthController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }


    @GetMapping("/login")
    public String loginPage() { // [REFACTORED]
        return "login";
    }

    @GetMapping("/update_password") // [REFACTORED] Rota
    public String showUpdatePasswordForm() {
        return "update_password";
    }

    @PostMapping("/update-password")
    public String handleUpdatePassword(@RequestParam String newPassword,
                                       @RequestParam String confirmPassword,
                                       RedirectAttributes redirectAttributes) {

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match. Please try again.");
            return "redirect:/update_password";
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();

        try {
            employeeService.updatePassword(userEmail, newPassword);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating password: " + e.getMessage());
            return "redirect:/update_password";
        }

        redirectAttributes.addFlashAttribute("success", "Password updated! Please log in again.");
        SecurityContextHolder.clearContext();

        return "redirect:/login";
    }
}