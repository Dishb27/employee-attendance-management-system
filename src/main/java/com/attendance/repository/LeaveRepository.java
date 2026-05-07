package com.attendance.repository;

import com.attendance.entity.Leave;
import com.attendance.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {

    List<Leave> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<Leave> findByStatusOrderByCreatedAtDesc(LeaveStatus status);

    List<Leave> findByEmployeeIdAndStatus(Long employeeId, LeaveStatus status);

    @Query("SELECT l FROM Leave l WHERE l.employee.id = :empId AND l.leaveType.id = :typeId AND YEAR(l.fromDate) = :year AND l.status = 'APPROVED'")
    List<Leave> findApprovedLeavesByEmployeeAndTypeAndYear(@Param("empId") Long empId,
                                                            @Param("typeId") Long typeId,
                                                            @Param("year") int year);

    @Query("SELECT SUM(l.totalDays) FROM Leave l WHERE l.employee.id = :empId AND l.leaveType.id = :typeId AND YEAR(l.fromDate) = :year AND l.status = 'APPROVED'")
    Integer sumApprovedDays(@Param("empId") Long empId, @Param("typeId") Long typeId, @Param("year") int year);

    @Query("SELECT l FROM Leave l WHERE l.fromDate <= :date AND l.toDate >= :date AND l.status = 'APPROVED'")
    List<Leave> findActiveLeavesByDate(@Param("date") LocalDate date);

    @Query("SELECT l FROM Leave l WHERE l.employee.department.id = :deptId AND l.fromDate BETWEEN :from AND :to")
    List<Leave> findByDepartmentAndDateRange(@Param("deptId") Long deptId,
                                              @Param("from") LocalDate from,
                                              @Param("to") LocalDate to);

    @Query("SELECT l FROM Leave l WHERE l.fromDate BETWEEN :from AND :to ORDER BY l.fromDate ASC")
    List<Leave> findByDateBetweenOrderByDateAsc(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
