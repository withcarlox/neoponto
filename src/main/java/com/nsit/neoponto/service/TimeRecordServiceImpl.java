package com.nsit.neoponto.service;

import com.nsit.neoponto.model.Employee;
import com.nsit.neoponto.model.TimeRecord;
import com.nsit.neoponto.repository.EmployeeRepository;
import com.nsit.neoponto.repository.TimeRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class TimeRecordServiceImpl implements TimeRecordService{

    private final TimeRecordRepository timeRecordRepository;
    private final EmployeeRepository employeeRepository;

    @Autowired
    public TimeRecordServiceImpl(TimeRecordRepository timeRecordRepository,
                                 EmployeeRepository employeeRepository) {
        this.timeRecordRepository = timeRecordRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public void clockInOrOut(Long employeeId) throws AccessDeniedException {

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        Employee employeeToClock = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        Optional<TimeRecord> existingRecord = findTodayRecord(employeeId, today);
        if (existingRecord.isEmpty()){
            createNewClockIn(employeeToClock, today, now);
        } else {
            applyCheckOut(existingRecord.get(), now);
        }
    }

    private Optional<TimeRecord> findTodayRecord(Long employeeId, LocalDate today){
        return timeRecordRepository
                .findAllByEmployeeIdOrderByDateDesc(employeeId)
                .stream()
                .filter(r -> r.getDate().equals(today))
                .findFirst();
    }

    private void createNewClockIn(Employee employee, LocalDate date, LocalTime time){
        TimeRecord newRecord = new TimeRecord();
        newRecord.setEmployee(employee);
        newRecord.setDate(date);
        newRecord.setClockIn(time);
        timeRecordRepository.save(newRecord);
    }

    private void applyCheckOut(TimeRecord existingRecord, LocalTime time){
        if (existingRecord.getClockOut() != null) {
            throw new IllegalStateException("This employee has already clocked in and out today.");
        }
        existingRecord.setClockOut(time);
        timeRecordRepository.save(existingRecord);
    }

    @Override
    public List<TimeRecord> findJourneyForUser(Employee employee){
        return timeRecordRepository.findAllByEmployeeIdOrderByDateDesc(employee.getId());
    }
}