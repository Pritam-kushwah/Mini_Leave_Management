package com.example.leavemgmt.service;

import com.example.leavemgmt.domain.*;
import com.example.leavemgmt.dto.*;
import com.example.leavemgmt.exception.BadRequestException;
import com.example.leavemgmt.exception.NotFoundException;
import com.example.leavemgmt.repository.EmployeeRepository;
import com.example.leavemgmt.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {
    private final LeaveRequestRepository leaveRepo;
    private final EmployeeRepository employeeRepo;

    @Transactional
    public LeaveResponse apply(ApplyLeaveRequest req) {
        var emp = employeeRepo.findById(req.employeeId())
                .orElseThrow(() -> new NotFoundException("Employee not found: " + req.employeeId()));

        LocalDate start = req.startDate();
        LocalDate end = req.endDate();
        if (end.isBefore(start)) throw new BadRequestException("End date cannot be before start date");
        if (start.isBefore(emp.getJoiningDate())) throw new BadRequestException("Cannot apply leave before joining date");

        long days = ChronoUnit.DAYS.between(start, end) + 1; // inclusive
        if (days <= 0) throw new BadRequestException("Invalid duration");

        // Overlap check against PENDING or APPROVED
        boolean overlaps = leaveRepo.existsOverlapping(emp.getId(), EnumSet.of(LeaveStatus.PENDING, LeaveStatus.APPROVED), start, end);
        if (overlaps) throw new BadRequestException("Overlapping leave exists for the period");

        // Check tentative balance (we deduct on APPROVAL, not on apply; but we can pre‑validate)
        if (emp.getLeaveBalance() < days) {
            throw new BadRequestException("Requested days (" + days + ") exceed available balance (" + emp.getLeaveBalance() + ")");
        }

        LeaveRequest lr = LeaveRequest.builder()
                .employee(emp)
                .startDate(start)
                .endDate(end)
                .status(LeaveStatus.PENDING)
                .reason(req.reason())
                .build();
        lr = leaveRepo.save(lr);
        return toResponse(lr);
    }

    @Transactional
    public LeaveResponse approve(LeaveDecisionRequest req) {
        var lr = leaveRepo.findById(req.leaveId())
                .orElseThrow(() -> new NotFoundException("Leave not found: " + req.leaveId()));
        if (lr.getStatus() == LeaveStatus.APPROVED) throw new BadRequestException("Already approved");
        if (lr.getStatus() == LeaveStatus.REJECTED) throw new BadRequestException("Cannot approve a rejected request");

        var emp = lr.getEmployee();
        long days = ChronoUnit.DAYS.between(lr.getStartDate(), lr.getEndDate()) + 1;
        if (emp.getLeaveBalance() < days) throw new BadRequestException("Insufficient balance at approval time");

        // Overlap revalidation at approval time (in case parallel requests happened)
        boolean overlaps = leaveRepo.existsOverlapping(emp.getId(), EnumSet.of(LeaveStatus.APPROVED), lr.getStartDate(), lr.getEndDate());
        if (overlaps) throw new BadRequestException("Overlaps with existing approved leave");

        emp.setLeaveBalance(emp.getLeaveBalance() - (int) days);
        lr.setStatus(LeaveStatus.APPROVED);
        // JPA will flush due to transactional boundary
        return toResponse(lr);
    }

    @Transactional
    public LeaveResponse reject(LeaveDecisionRequest req) {
        var lr = leaveRepo.findById(req.leaveId())
                .orElseThrow(() -> new NotFoundException("Leave not found: " + req.leaveId()));
        if (lr.getStatus() == LeaveStatus.REJECTED) throw new BadRequestException("Already rejected");
        if (lr.getStatus() == LeaveStatus.APPROVED) throw new BadRequestException("Cannot reject an approved request");
        lr.setStatus(LeaveStatus.REJECTED);
        return toResponse(lr);
    }

    @Transactional(readOnly = true)
    public int getLeaveBalance(Long employeeId) {
        var emp = employeeRepo.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + employeeId));
        return emp.getLeaveBalance();
    }

    @Transactional(readOnly = true)
    public List<LeaveResponse> listByEmployee(Long employeeId) {
        employeeRepo.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + employeeId));
        return leaveRepo.findByEmployee_Id(employeeId).stream().map(this::toResponse).toList();
    }

    private LeaveResponse toResponse(LeaveRequest l) {
        return new LeaveResponse(
                l.getId(),
                l.getEmployee().getId(),
                l.getEmployee().getName(),
                l.getStartDate(),
                l.getEndDate(),
                l.getStatus(),
                l.getReason()
        );
    }
}
