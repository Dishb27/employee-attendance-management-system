package com.attendance.dto;

import com.attendance.enums.LeaveStatus;
import com.attendance.enums.OvertimeStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class LeaveDto {

    @Data
    public static class Request {
        @NotNull private Long leaveTypeId;
        @NotNull private LocalDate fromDate;
        @NotNull private LocalDate toDate;
        @NotBlank private String reason;
    }

    @Data
    public static class ApprovalRequest {
        @NotNull private LeaveStatus status;
        private String remarks;
    }

    @Data
    public static class Response {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private String leaveTypeName;
        private LocalDate fromDate;
        private LocalDate toDate;
        private Integer totalDays;
        private String reason;
        private LeaveStatus status;
        private String approverName;
        private String approverRemarks;
        private LocalDateTime approvedAt;
        private LocalDateTime createdAt;
    }

    @Data
    public static class BalanceResponse {
        private Long leaveTypeId;
        private String leaveTypeName;
        private int maxDays;
        private int usedDays;
        private int remainingDays;
    }
}
