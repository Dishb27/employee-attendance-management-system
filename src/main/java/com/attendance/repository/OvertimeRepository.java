package com.attendance.repository;

import com.attendance.entity.Overtime;
import com.attendance.enums.OvertimeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OvertimeRepository extends JpaRepository<Overtime, Long> {
    List<Overtime> findByEmployeeIdOrderByDateDesc(Long employeeId);
    List<Overtime> findByStatusOrderByDateDesc(OvertimeStatus status);
    List<Overtime> findByEmployeeIdAndDateBetween(Long employeeId, LocalDate from, LocalDate to);

    @Query("SELECT SUM(o.hours) FROM Overtime o WHERE o.employee.id = :empId AND o.status = 'APPROVED' AND o.date BETWEEN :from AND :to")
    Double sumApprovedOvertimeHours(@Param("empId") Long empId, @Param("from") LocalDate from, @Param("to") LocalDate to);
}
