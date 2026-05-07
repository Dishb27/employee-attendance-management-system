package com.attendance.service.impl;

import com.attendance.dto.*;
import com.attendance.entity.Employee;
import com.attendance.enums.AttendanceStatus;
import com.attendance.enums.LeaveStatus;
import com.attendance.enums.OvertimeStatus;
import com.attendance.repository.*;
import com.attendance.service.AttendanceService;
import com.attendance.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRepository leaveRepository;
    private final OvertimeRepository overtimeRepository;
    private final DepartmentRepository departmentRepository;
    private final AttendanceServiceImpl attendanceService;
    private final LeaveServiceImpl leaveService;

    public DashboardDto.EmployeeDashboard getEmployeeDashboard(Long employeeId) {
        DashboardDto.EmployeeDashboard dash = new DashboardDto.EmployeeDashboard();
        LocalDate today = LocalDate.now();

        // Today's attendance
        dash.setTodayAttendance(
                attendanceRepository.findByEmployeeIdAndDate(employeeId, today)
                        .map(attendanceService::toResponse).orElse(null)
        );

        // Recent history (last 10 records)
        dash.setRecentHistory(
                attendanceRepository.findByEmployeeIdOrderByDateDesc(employeeId)
                        .stream().limit(10)
                        .map(attendanceService::toResponse)
                        .collect(Collectors.toList())
        );

        // Leave balances
        dash.setLeaveBalances(leaveService.getLeaveBalances(employeeId));

        // Pending leaves
        dash.setPendingLeaves(
                leaveRepository.findByEmployeeIdAndStatus(employeeId, LeaveStatus.PENDING)
                        .stream().map(leaveService::toResponse).collect(Collectors.toList())
        );

        // Current month stats
        dash.setCurrentMonthStats(
                attendanceService.getMonthlyStats(employeeId, today.getYear(), today.getMonthValue())
        );

        return dash;
    }

    public DashboardDto.AdminDashboard getAdminDashboard() {
        DashboardDto.AdminDashboard dash = new DashboardDto.AdminDashboard();
        LocalDate today = LocalDate.now();

        dash.setTotalEmployees(employeeRepository.count());

        // Today's stats
        var todayRecords = attendanceRepository.findByDateOrderByEmployee_FirstNameAsc(today);
        dash.setPresentToday(todayRecords.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT || a.getStatus() == AttendanceStatus.LATE).count());
        dash.setAbsentToday(todayRecords.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count());
        dash.setOnLeaveToday(todayRecords.stream().filter(a -> a.getStatus() == AttendanceStatus.ON_LEAVE).count());
        dash.setLateToday(todayRecords.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count());

        // Pending requests
        dash.setPendingLeaveRequests(
                leaveRepository.findByStatusOrderByCreatedAtDesc(LeaveStatus.PENDING).size()
        );
        dash.setPendingOvertimeRequests(
                overtimeRepository.findByStatusOrderByDateDesc(OvertimeStatus.PENDING).size()
        );

        // Department stats
        dash.setDepartmentStats(buildDepartmentStats(today));

        // Recent attendance (last 20)
        dash.setRecentAttendance(
                todayRecords.stream().limit(20)
                        .map(attendanceService::toResponse)
                        .collect(Collectors.toList())
        );

        dash.setTodayReport(attendanceService.getDailyReport(today));

        return dash;
    }

    private List<Map<String, Object>> buildDepartmentStats(LocalDate date) {
        return departmentRepository.findAll().stream().map(dept -> {
            Map<String, Object> m = new HashMap<>();
            m.put("departmentId", dept.getId());
            m.put("departmentName", dept.getName());
            m.put("totalEmployees", employeeRepository.countByDepartmentId(dept.getId()));
            var records = attendanceRepository.findByDepartmentAndDateRange(dept.getId(), date, date);
            m.put("present", records.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT || a.getStatus() == AttendanceStatus.LATE).count());
            m.put("absent", records.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count());
            return m;
        }).collect(Collectors.toList());
    }
}
