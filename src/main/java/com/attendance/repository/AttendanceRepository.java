package com.attendance.repository;

import com.attendance.entity.Attendance;
import com.attendance.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByEmployeeIdAndDate(Long employeeId, LocalDate date);

    List<Attendance> findByEmployeeIdOrderByDateDesc(Long employeeId);

    List<Attendance> findByEmployeeIdAndDateBetweenOrderByDate(Long employeeId, LocalDate from, LocalDate to);

    List<Attendance> findByDateOrderByEmployee_FirstNameAsc(LocalDate date);

    List<Attendance> findByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);

    @Query("SELECT a FROM Attendance a WHERE a.employee.department.id = :deptId AND a.date BETWEEN :from AND :to")
    List<Attendance> findByDepartmentAndDateRange(@Param("deptId") Long deptId,
                                                   @Param("from") LocalDate from,
                                                   @Param("to") LocalDate to);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.employee.id = :empId AND a.status = :status AND a.date BETWEEN :from AND :to")
    long countByEmployeeAndStatusAndDateRange(@Param("empId") Long empId,
                                               @Param("status") AttendanceStatus status,
                                               @Param("from") LocalDate from,
                                               @Param("to") LocalDate to);

    @Query("SELECT a FROM Attendance a WHERE a.status = :status AND a.date BETWEEN :from AND :to")
    List<Attendance> findByStatusAndDateRange(@Param("status") AttendanceStatus status,
                                               @Param("from") LocalDate from,
                                               @Param("to") LocalDate to);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.isLate = true AND a.date BETWEEN :from AND :to")
    long countLateArrivals(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT SUM(a.workingHours) FROM Attendance a WHERE a.employee.id = :empId AND a.date BETWEEN :from AND :to")
    Double sumWorkingHours(@Param("empId") Long empId, @Param("from") LocalDate from, @Param("to") LocalDate to);
}
