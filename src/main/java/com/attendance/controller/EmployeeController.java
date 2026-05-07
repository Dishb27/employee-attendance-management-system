package com.attendance.controller;

import com.attendance.dto.ApiResponse;
import com.attendance.dto.EmployeeDto;
import com.attendance.entity.User;
import com.attendance.exception.AppException;
import com.attendance.repository.UserRepository;
import com.attendance.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> getMe(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new AppException("User not found"));
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeeByUserId(user.getId())));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> updateMe(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody EmployeeDto.UpdateRequest request) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new AppException("User not found"));
        EmployeeDto.Response emp = employeeService.getEmployeeByUserId(user.getId());
        // Restrict self-update fields
        EmployeeDto.UpdateRequest safeReq = new EmployeeDto.UpdateRequest();
        safeReq.setPhone(request.getPhone());
        safeReq.setAddress(request.getAddress());
        return ResponseEntity.ok(ApiResponse.success(employeeService.updateEmployee(emp.getId(), safeReq)));
    }

    // ─── Admin Endpoints ───────────────────────────────────────────────────────

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> create(@Valid @RequestBody EmployeeDto.CreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.createEmployee(request)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','HR','PAYROLL_OFFICER')")
    public ResponseEntity<ApiResponse<List<EmployeeDto.Response>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getAllEmployees()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR','PAYROLL_OFFICER')")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeeById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<EmployeeDto.Response>> update(
            @PathVariable Long id, @RequestBody EmployeeDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.updateEmployee(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.success("Employee deactivated", null));
    }

    @GetMapping("/department/{deptId}")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<EmployeeDto.Response>>> getByDepartment(@PathVariable Long deptId) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeesByDepartment(deptId)));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public ResponseEntity<ApiResponse<List<EmployeeDto.Summary>>> search(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.searchEmployees(q)));
    }
}
