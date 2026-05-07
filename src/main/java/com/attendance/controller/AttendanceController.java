package com.attendance.controller;

import com.attendance.dto.ApiResponse;
import com.attendance.dto.AttendanceDto;
import com.attendance.entity.Employee;
import com.attendance.entity.User;
import com.attendance.exception.AppException;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.UserRepository;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    @PostMapping("/check-in")
    public ResponseEntity<ApiResponse<AttendanceDto.Response>> checkIn(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody(required = false) AttendanceDto.CheckInRequest request) {
        Long employeeId = getEmployeeId(userDetails);
        if (request == null) request = new AttendanceDto.CheckInRequest();
        return ResponseEntity.ok(ApiResponse.success(attendanceService.checkIn(employeeId, request)));
    }

    @PostMapping("/check-out")
    public ResponseEntity<ApiResponse<AttendanceDto.Response>> checkOut(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(attendanceService.checkOut(employeeId)));
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<AttendanceDto.Response>> getToday(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getTodayAttendance(employeeId)));
    }

    @GetMapping("/my-history")
    public ResponseEntity<ApiResponse<List<AttendanceDto.Response>>> getMyHistory(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getEmployeeAttendance(employeeId, from, to)));
    }

    @GetMapping("/my-stats")
    public ResponseEntity<ApiResponse<AttendanceDto.MonthlyStats>> getMyStats(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int year,
            @RequestParam(defaultValue = "0") int month) {
        Long employeeId = getEmployeeId(userDetails);
        if (year == 0) year = LocalDate.now().getYear();
        if (month == 0) month = LocalDate.now().getMonthValue();
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getMonthlyStats(employeeId, year, month)));
    }

    // ─── Admin Endpoints ───────────────────────────────────────────────────────

    @GetMapping("/daily")
    @PreAuthorize("hasAnyRole('ADMIN','HR','PAYROLL_OFFICER')")
    public ResponseEntity<ApiResponse<List<AttendanceDto.Response>>> getDailyAttendance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getDailyAttendance(date)));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','PAYROLL_OFFICER')")
    public ResponseEntity<ApiResponse<List<AttendanceDto.Response>>> getEmployeeAttendance(
            @PathVariable Long employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getEmployeeAttendance(employeeId, from, to)));
    }

    @GetMapping("/employee/{employeeId}/stats")
    @PreAuthorize("hasAnyRole('ADMIN','HR','PAYROLL_OFFICER')")
    public ResponseEntity<ApiResponse<AttendanceDto.MonthlyStats>> getEmployeeStats(
            @PathVariable Long employeeId,
            @RequestParam int year, @RequestParam int month) {
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getMonthlyStats(employeeId, year, month)));
    }

    @PostMapping("/correct")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<AttendanceDto.Response>> correctAttendance(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody AttendanceDto.ManualCorrection request) {
        Long adminId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(attendanceService.correctAttendance(request, adminId)));
    }

    @GetMapping("/daily-report")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<AttendanceDto.DailyReport>> getDailyReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getDailyReport(date)));
    }

    // ─── Helpers ───────────────────────────────────────────────────────────────

    private Long getEmployeeId(UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new AppException("User not found"));
        Employee emp = employeeRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AppException("Employee not found"));
        return emp.getId();
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new AppException("User not found")).getId();
    }
}
