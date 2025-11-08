package com.nsit.neoponto.repository;

import com.nsit.neoponto.model.TimeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimeRecordRepository extends JpaRepository<TimeRecord, Long> {
    List<TimeRecord> findAllByEmployeeIdOrderByDateDesc(Long employeeId);
}