package com.attendance.controller;

import com.attendance.dto.ApiResponse;
import com.attendance.dto.LeaveDto;
import com.attendance.entity.Employee;
import com.attendance.entity.User;
import com.attendance.exception.AppException;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.UserRepository;
import com.attendance.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<LeaveDto.Response>> applyLeave(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody LeaveDto.Request request) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(leaveService.applyLeave(employeeId, request)));
    }

    @GetMapping("/my-leaves")
    public ResponseEntity<ApiResponse<List<LeaveDto.Response>>> getMyLeaves(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(leaveService.getEmployeeLeaves(employeeId)));
    }

    @GetMapping("/my-balance")
    public ResponseEntity<ApiResponse<List<LeaveDto.BalanceResponse>>> getMyBalance(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(leaveService.getLeaveBalances(employeeId)));
    }

    @PatchMapping("/{leaveId}/cancel")
    public ResponseEntity<ApiResponse<LeaveDto.Response>> cancelLeave(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long leaveId) {
        Long employeeId = getEmployeeId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(leaveService.cancelLeave(leaveId, employeeId)));
    }

    @GetMapping("/{leaveId}")
    public ResponseEntity<ApiResponse<LeaveDto.Response>> getLeave(@PathVariable Long leaveId) {
        return ResponseEntity.ok(ApiResponse.success(leaveService.getLeaveById(leaveId)));
    }

    // ─── Admin / HR Endpoints ─────────────────────────────────────────────────

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<LeaveDto.Response>>> getPendingLeaves() {
        return ResponseEntity.ok(ApiResponse.success(leaveService.getPendingLeaves()));
    }

    @PatchMapping("/{leaveId}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<LeaveDto.Response>> approveLeave(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long leaveId,
            @Valid @RequestBody LeaveDto.ApprovalRequest request) {
        Long approverId = getUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(leaveService.approveLeave(leaveId, approverId, request)));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','PAYROLL_OFFICER')")
    public ResponseEntity<ApiResponse<List<LeaveDto.Response>>> getEmployeeLeaves(@PathVariable Long employeeId) {
        return ResponseEntity.ok(ApiResponse.success(leaveService.getEmployeeLeaves(employeeId)));
    }

    @GetMapping("/employee/{employeeId}/balance")
    @PreAuthorize("hasAnyRole('ADMIN','HR','PAYROLL_OFFICER')")
    public ResponseEntity<ApiResponse<List<LeaveDto.BalanceResponse>>> getEmployeeBalance(@PathVariable Long employeeId) {
        return ResponseEntity.ok(ApiResponse.success(leaveService.getLeaveBalances(employeeId)));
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
