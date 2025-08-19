package com.example.leavemgmt.repository;

import com.example.leavemgmt.domain.LeaveRequest;
import com.example.leavemgmt.domain.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM LeaveRequest l " +
           "WHERE l.employee.id = :empId AND l.status IN :statuses " +
           "AND l.startDate <= :end AND l.endDate >= :start")
    boolean existsOverlapping(@Param("empId") Long employeeId,
                              @Param("statuses") Collection<LeaveStatus> statuses,
                              @Param("start") LocalDate start,
                              @Param("end") LocalDate end);

    List<LeaveRequest> findByEmployee_Id(Long employeeId);
}
