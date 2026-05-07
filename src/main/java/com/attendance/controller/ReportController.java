package com.attendance.controller;

import com.attendance.service.impl.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','HR','PAYROLL_OFFICER')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/daily-attendance")
    public ResponseEntity<byte[]> dailyAttendance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) date = LocalDate.now();
        byte[] data = reportService.generateDailyAttendanceExcel(date);
        return buildExcelResponse(data, "daily-attendance-" + date + ".xlsx");
    }

    @GetMapping("/monthly-attendance")
    public ResponseEntity<byte[]> monthlyAttendance(
            @RequestParam int year, @RequestParam int month) {
        byte[] data = reportService.generateMonthlyAttendanceExcel(year, month);
        return buildExcelResponse(data, "monthly-attendance-" + year + "-" + month + ".xlsx");
    }

    @GetMapping("/leave-report")
    public ResponseEntity<byte[]> leaveReport(@RequestParam int year) {
        byte[] data = reportService.generateLeaveReportExcel(year);
        return buildExcelResponse(data, "leave-report-" + year + ".xlsx");
    }

    @GetMapping("/overtime-report")
    public ResponseEntity<byte[]> overtimeReport(
            @RequestParam int year, @RequestParam int month) {
        byte[] data = reportService.generateOvertimeReportExcel(year, month);
        return buildExcelResponse(data, "overtime-report-" + year + "-" + month + ".xlsx");
    }

    private ResponseEntity<byte[]> buildExcelResponse(byte[] data, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(data.length)
                .body(data);
    }
}
