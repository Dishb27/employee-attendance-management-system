package com.attendance.controller;

import com.attendance.dto.ApiResponse;
import com.attendance.dto.OvertimeDto;
import com.attendance.entity.Employee;
import com.attendance.entity.User;
import com.attendance.exception.AppException;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.UserRepository;
import com.attendance.service.OvertimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/overtime")
@RequiredArgsConstructor
public class OvertimeController {

    private final OvertimeService overtimeService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<OvertimeDto.Response>> submit(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody OvertimeDto.Request request) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(overtimeService.submitOvertime(employeeId, request)));
    }

    @GetMapping("/my-overtime")
    public ResponseEntity<ApiResponse<List<OvertimeDto.Response>>> getMyOvertime(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(overtimeService.getEmployeeOvertimes(employeeId)));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<OvertimeDto.Response>>> getPending() {
        return ResponseEntity.ok(ApiResponse.success(overtimeService.getPendingOvertimes()));
    }

    @PatchMapping("/{overtimeId}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<OvertimeDto.Response>> approve(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long overtimeId,
            @Valid @RequestBody OvertimeDto.ApprovalRequest request) {
        Long approverId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(overtimeService.approveOvertime(overtimeId, approverId, request)));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','PAYROLL_OFFICER')")
    public ResponseEntity<ApiResponse<List<OvertimeDto.Response>>> getEmployeeOvertime(@PathVariable Long employeeId) {
        return ResponseEntity.ok(ApiResponse.success(overtimeService.getEmployeeOvertimes(employeeId)));
    }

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
