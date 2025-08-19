package com.example.leavemgmt.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CreateEmployeeRequest(
    @NotBlank String name,
    @NotBlank @Email String email,
    @NotBlank String department,
    @NotNull LocalDate joiningDate,
    Integer initialLeaveBalance // optional, default 20 if null
) {}
