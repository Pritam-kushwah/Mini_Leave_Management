package com.example.leavemgmt.service;

import com.example.leavemgmt.domain.Employee;
import com.example.leavemgmt.dto.CreateEmployeeRequest;
import com.example.leavemgmt.dto.EmployeeResponse;
import com.example.leavemgmt.exception.BadRequestException;
import com.example.leavemgmt.exception.NotFoundException;
import com.example.leavemgmt.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    @Transactional
    public EmployeeResponse create(CreateEmployeeRequest req) {
        employeeRepository.findByEmail(req.email()).ifPresent(e -> {
            throw new BadRequestException("Email already exists: " + req.email());
        });
        int balance = req.initialLeaveBalance() == null ? 20 : Math.max(0, req.initialLeaveBalance());
        Employee emp = Employee.builder()
                .name(req.name())
                .email(req.email())
                .department(req.department())
                .joiningDate(req.joiningDate())
                .leaveBalance(balance)
                .build();
        emp = employeeRepository.save(emp);
        return toResponse(emp);
    }

    @Transactional(readOnly = true)
    public Employee getById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + id));
    }

    public static EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(e.getId(), e.getName(), e.getEmail(), e.getDepartment(), e.getJoiningDate(), e.getLeaveBalance());
    }
}
