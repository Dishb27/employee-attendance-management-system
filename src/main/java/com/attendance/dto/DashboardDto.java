package com.attendance.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

public class DashboardDto {

    @Data
    public static class EmployeeDashboard {
        private AttendanceDto.Response todayAttendance;
        private List<AttendanceDto.Response> recentHistory;
        private List<LeaveDto.BalanceResponse> leaveBalances;
        private List<LeaveDto.Response> pendingLeaves;
        private AttendanceDto.MonthlyStats currentMonthStats;
    }

    @Data
    public static class AdminDashboard {
        private long totalEmployees;
        private long presentToday;
        private long absentToday;
        private long onLeaveToday;
        private long lateToday;
        private long pendingLeaveRequests;
        private long pendingOvertimeRequests;
        private List<Map<String, Object>> departmentStats;
        private List<AttendanceDto.Response> recentAttendance;
        private AttendanceDto.DailyReport todayReport;
    }
}
