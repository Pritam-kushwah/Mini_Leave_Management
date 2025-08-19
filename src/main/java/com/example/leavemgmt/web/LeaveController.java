package com.example.leavemgmt.web;

import com.example.leavemgmt.dto.*;
import com.example.leavemgmt.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {
    private final LeaveService leaveService;

    @PostMapping("/apply")
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveResponse apply(@Valid @RequestBody ApplyLeaveRequest req) {
        return leaveService.apply(req);
    }

    @PutMapping("/approve")
    public LeaveResponse approve(@Valid @RequestBody LeaveDecisionRequest req) {
        return leaveService.approve(req);
    }

    @PutMapping("/reject")
    public LeaveResponse reject(@Valid @RequestBody LeaveDecisionRequest req) {
        return leaveService.reject(req);
    }

    @GetMapping("/employee/{employeeId}")
    public List<LeaveResponse> list(@PathVariable Long employeeId) {
        return leaveService.listByEmployee(employeeId);
    }
}
