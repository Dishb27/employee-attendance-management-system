package com.attendance.dto;

import com.attendance.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

public class AttendanceDto {

    @Data
    public static class CheckInRequest {
        private boolean qrCode;
        private Double latitude;
        private Double longitude;
    }

    @Data
    public static class ManualCorrection {
        @NotNull private Long employeeId;
        @NotNull private LocalDate date;
        private LocalTime checkIn;
        private LocalTime checkOut;
        private AttendanceStatus status;
        private String remarks;
    }

    @Data
    public static class Response {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String departmentName;
        private LocalDate date;
        private LocalTime checkIn;
        private LocalTime checkOut;
        private AttendanceStatus status;
        private Double workingHours;
        private Double overtimeHours;
        private Boolean isLate;
        private Integer lateMinutes;
        private Boolean isEarlyDeparture;
        private String remarks;
        private Boolean qrCheckedIn;
    }

    @Data
    public static class MonthlyStats {
        private Long employeeId;
        private String employeeName;
        private int year;
        private int month;
        private long presentDays;
        private long absentDays;
        private long lateDays;
        private long leaveDays;
        private long halfDays;
        private Double totalWorkingHours;
        private Double totalOvertimeHours;
    }

    @Data
    public static class DailyReport {
        private LocalDate date;
        private long totalEmployees;
        private long present;
        private long absent;
        private long late;
        private long onLeave;
        private long holiday;
    }
}
