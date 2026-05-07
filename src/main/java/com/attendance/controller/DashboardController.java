package com.attendance.controller;

import com.attendance.dto.ApiResponse;
import com.attendance.dto.DashboardDto;
import com.attendance.entity.Employee;
import com.attendance.entity.User;
import com.attendance.exception.AppException;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.UserRepository;
import com.attendance.service.impl.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    @GetMapping("/employee")
    public ResponseEntity<ApiResponse<DashboardDto.EmployeeDashboard>> getEmployeeDashboard(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getEmployeeDashboard(employeeId)));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<DashboardDto.AdminDashboard>> getAdminDashboard() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getAdminDashboard()));
    }

    private Long getEmployeeId(UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new AppException("User not found"));
        Employee emp = employeeRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AppException("Employee not found"));
        return emp.getId();
    }
}
