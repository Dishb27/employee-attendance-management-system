package com.attendance.dto;

import com.attendance.enums.OvertimeStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class OvertimeDto {

    @Data
    public static class Request {
        @NotNull private LocalDate date;
        @NotNull private LocalTime startTime;
        @NotNull private LocalTime endTime;
        @NotBlank private String justification;
    }

    @Data
    public static class ApprovalRequest {
        @NotNull private OvertimeStatus status;
        private String remarks;
    }

    @Data
    public static class Response {
        private Long id;
        private Long employeeId;
        private String employeeName;
        private LocalDate date;
        private LocalTime startTime;
        private LocalTime endTime;
        private Double hours;
        private String justification;
        private OvertimeStatus status;
        private String approverName;
        private String approverRemarks;
        private LocalDateTime createdAt;
    }
}
