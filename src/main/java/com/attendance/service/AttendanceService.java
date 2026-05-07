package com.attendance.service;

import com.attendance.dto.AttendanceDto;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    AttendanceDto.Response checkIn(Long employeeId, AttendanceDto.CheckInRequest request);
    AttendanceDto.Response checkOut(Long employeeId);
    AttendanceDto.Response getTodayAttendance(Long employeeId);
    List<AttendanceDto.Response> getEmployeeAttendance(Long employeeId, LocalDate from, LocalDate to);
    List<AttendanceDto.Response> getDailyAttendance(LocalDate date);
    AttendanceDto.Response correctAttendance(AttendanceDto.ManualCorrection request, Long adminId);
    AttendanceDto.MonthlyStats getMonthlyStats(Long employeeId, int year, int month);
    AttendanceDto.DailyReport getDailyReport(LocalDate date);
    void autoMarkAbsentees(LocalDate date);
}
