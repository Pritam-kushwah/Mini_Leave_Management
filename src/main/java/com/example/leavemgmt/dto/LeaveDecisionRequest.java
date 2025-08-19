package com.example.leavemgmt.dto;

import jakarta.validation.constraints.NotNull;

public record LeaveDecisionRequest(@NotNull Long leaveId) {}
