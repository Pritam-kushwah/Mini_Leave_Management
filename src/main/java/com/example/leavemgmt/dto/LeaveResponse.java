package com.example.leavemgmt.dto;

import com.example.leavemgmt.domain.LeaveStatus;
import java.time.LocalDate;

public record LeaveResponse(
    Long id,
    Long employeeId,
    String employeeName,
    LocalDate startDate,
    LocalDate endDate,
    LeaveStatus status,
    String reason
) {}
