package com.attendance.dto;

import com.attendance.enums.Role;
import com.attendance.enums.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class EmployeeDto {

    @Data
    public static class CreateRequest {
        @NotBlank private String username;
        @NotBlank private String email;
        @NotBlank private String password;
        @NotBlank private String firstName;
        @NotBlank private String lastName;
        @NotBlank private String designation;
        @NotNull  private LocalDate joinDate;
        private String phone;
        private String address;
        private Long departmentId;
        private Long shiftId;
        private Role role;
    }

    @Data
    public static class UpdateRequest {
        private String firstName;
        private String lastName;
        private String designation;
        private String phone;
        private String address;
        private Long departmentId;
        private Long shiftId;
        private UserStatus status;
    }

    @Data
    public static class Response {
        private Long id;
        private String employeeId;
        private String username;
        private String email;
        private String firstName;
        private String lastName;
        private String fullName;
        private String designation;
        private LocalDate joinDate;
        private String phone;
        private String address;
        private String departmentName;
        private Long departmentId;
        private String shiftName;
        private Long shiftId;
        private String role;
        private String status;
        private LocalDateTime createdAt;
    }

    @Data
    public static class Summary {
        private Long id;
        private String fullName;
        private String designation;
        private String departmentName;
        private String email;
        private String status;
    }
}
