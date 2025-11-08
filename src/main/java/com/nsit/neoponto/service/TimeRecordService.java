package com.nsit.neoponto.service;

import com.nsit.neoponto.model.Employee;
import com.nsit.neoponto.model.TimeRecord;
import org.springframework.security.access.AccessDeniedException;
import java.util.List;

public interface TimeRecordService {
    void clockInOrOut(Long employeeId) throws AccessDeniedException;
    List<TimeRecord> findJourneyForUser(Employee employee);
}