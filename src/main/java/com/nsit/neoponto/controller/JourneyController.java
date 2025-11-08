package com.nsit.neoponto.controller;

import com.nsit.neoponto.model.Employee;
import com.nsit.neoponto.model.TimeRecord;
import com.nsit.neoponto.service.EmployeeService;
import com.nsit.neoponto.service.TimeRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/my-journey")
public class JourneyController {

    private final EmployeeService employeeService;
    private final TimeRecordService timeRecordService;

    @Autowired
    public JourneyController(EmployeeService employeeService, TimeRecordService timeRecordService) {
        this.employeeService = employeeService;
        this.timeRecordService = timeRecordService;
    }

    @GetMapping
    public String showJourneyPage(Model model, Authentication authentication){
        String email = authentication.getName();

        Employee currentEmployee = employeeService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        List<TimeRecord> journeyRecords = timeRecordService.findJourneyForUser(currentEmployee);

        model.addAttribute("journeyRecords", journeyRecords);
        model.addAttribute("userName", currentEmployee.getName());

        return "my_journey";
    }
}