package com.example.leavemgmt.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ApplyLeaveRequest(
    @NotNull Long employeeId,
    @NotNull LocalDate startDate,
    @NotNull LocalDate endDate,
    String reason
) {}
