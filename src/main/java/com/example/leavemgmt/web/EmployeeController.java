package com.example.leavemgmt.web;

import com.example.leavemgmt.dto.CreateEmployeeRequest;
import com.example.leavemgmt.dto.EmployeeResponse;
import com.example.leavemgmt.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
    
    private final EmployeeService employeeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody CreateEmployeeRequest req) {
        return employeeService.create(req);
    }

    @GetMapping("/{id}/leave-balance")
    public Integer balance(@PathVariable Long id) {
        return employeeService.getById(id).getLeaveBalance();
    }
}
