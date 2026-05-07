package com.attendance.controller;

import com.attendance.dto.ApiResponse;
import com.attendance.entity.*;
import com.attendance.exception.AppException;
import com.attendance.repository.*;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','HR')")
public class AdminController {

    private final DepartmentRepository departmentRepository;
    private final ShiftRepository shiftRepository;
    private final HolidayRepository holidayRepository;
    private final LeaveTypeRepository leaveTypeRepository;

    // ─── Departments ──────────────────────────────────────────────────────────

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<Department>>> getDepartments() {
        return ResponseEntity.ok(ApiResponse.success(departmentRepository.findAll()));
    }

    @PostMapping("/departments")
    public ResponseEntity<ApiResponse<Department>> createDepartment(@RequestBody DeptRequest req) {
        if (departmentRepository.existsByName(req.getName()))
            throw new AppException("Department already exists");
        Department dept = Department.builder()
                .name(req.getName())
                .description(req.getDescription())
                .managerName(req.getManagerName())
                .build();
        return ResponseEntity.ok(ApiResponse.success(departmentRepository.save(dept)));
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<ApiResponse<Department>> updateDepartment(@PathVariable Long id, @RequestBody DeptRequest req) {
        Department dept = departmentRepository.findById(id).orElseThrow(() -> new AppException("Department not found"));
        if (req.getName() != null) dept.setName(req.getName());
        if (req.getDescription() != null) dept.setDescription(req.getDescription());
        if (req.getManagerName() != null) dept.setManagerName(req.getManagerName());
        return ResponseEntity.ok(ApiResponse.success(departmentRepository.save(dept)));
    }

    @DeleteMapping("/departments/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        departmentRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Department deleted", null));
    }

    // ─── Shifts ───────────────────────────────────────────────────────────────

    @GetMapping("/shifts")
    public ResponseEntity<ApiResponse<List<Shift>>> getShifts() {
        return ResponseEntity.ok(ApiResponse.success(shiftRepository.findByIsActiveTrue()));
    }

    @PostMapping("/shifts")
    public ResponseEntity<ApiResponse<Shift>> createShift(@RequestBody ShiftRequest req) {
        if (shiftRepository.existsByName(req.getName()))
            throw new AppException("Shift already exists");
        Shift shift = Shift.builder()
                .name(req.getName())
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .gracePeriod(req.getGracePeriod() != null ? req.getGracePeriod() : 15)
                .workingHours(req.getWorkingHours())
                .isActive(true)
                .build();
        return ResponseEntity.ok(ApiResponse.success(shiftRepository.save(shift)));
    }

    @PutMapping("/shifts/{id}")
    public ResponseEntity<ApiResponse<Shift>> updateShift(@PathVariable Long id, @RequestBody ShiftRequest req) {
        Shift shift = shiftRepository.findById(id).orElseThrow(() -> new AppException("Shift not found"));
        if (req.getName() != null) shift.setName(req.getName());
        if (req.getStartTime() != null) shift.setStartTime(req.getStartTime());
        if (req.getEndTime() != null) shift.setEndTime(req.getEndTime());
        if (req.getGracePeriod() != null) shift.setGracePeriod(req.getGracePeriod());
        if (req.getWorkingHours() != null) shift.setWorkingHours(req.getWorkingHours());
        return ResponseEntity.ok(ApiResponse.success(shiftRepository.save(shift)));
    }

    // ─── Holidays ─────────────────────────────────────────────────────────────

    @GetMapping("/holidays")
    public ResponseEntity<ApiResponse<List<Holiday>>> getHolidays() {
        return ResponseEntity.ok(ApiResponse.success(holidayRepository.findAll()));
    }

    @PostMapping("/holidays")
    public ResponseEntity<ApiResponse<Holiday>> createHoliday(@RequestBody HolidayRequest req) {
        if (holidayRepository.existsByDate(req.getDate()))
            throw new AppException("Holiday already exists on this date");
        Holiday holiday = Holiday.builder()
                .name(req.getName())
                .date(req.getDate())
                .description(req.getDescription())
                .isRecurring(req.getIsRecurring() != null && req.getIsRecurring())
                .build();
        return ResponseEntity.ok(ApiResponse.success(holidayRepository.save(holiday)));
    }

    @DeleteMapping("/holidays/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHoliday(@PathVariable Long id) {
        holidayRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Holiday deleted", null));
    }

    // ─── Leave Types ──────────────────────────────────────────────────────────

    @GetMapping("/leave-types")
    public ResponseEntity<ApiResponse<List<LeaveType>>> getLeaveTypes() {
        return ResponseEntity.ok(ApiResponse.success(leaveTypeRepository.findAll()));
    }

    @PostMapping("/leave-types")
    public ResponseEntity<ApiResponse<LeaveType>> createLeaveType(@RequestBody LeaveTypeRequest req) {
        if (leaveTypeRepository.existsByName(req.getName()))
            throw new AppException("Leave type already exists");
        LeaveType lt = LeaveType.builder()
                .name(req.getName())
                .maxDays(req.getMaxDays())
                .carryoverDays(req.getCarryoverDays() != null ? req.getCarryoverDays() : 0)
                .isPaid(req.getIsPaid() != null ? req.getIsPaid() : true)
                .description(req.getDescription())
                .build();
        return ResponseEntity.ok(ApiResponse.success(leaveTypeRepository.save(lt)));
    }

    @PutMapping("/leave-types/{id}")
    public ResponseEntity<ApiResponse<LeaveType>> updateLeaveType(@PathVariable Long id, @RequestBody LeaveTypeRequest req) {
        LeaveType lt = leaveTypeRepository.findById(id).orElseThrow(() -> new AppException("Leave type not found"));
        if (req.getMaxDays() != null) lt.setMaxDays(req.getMaxDays());
        if (req.getCarryoverDays() != null) lt.setCarryoverDays(req.getCarryoverDays());
        if (req.getDescription() != null) lt.setDescription(req.getDescription());
        return ResponseEntity.ok(ApiResponse.success(leaveTypeRepository.save(lt)));
    }

    // ─── Inner Request DTOs ───────────────────────────────────────────────────

    @Data static class DeptRequest { private String name; private String description; private String managerName; }
    @Data static class ShiftRequest { private String name; private LocalTime startTime; private LocalTime endTime; private Integer gracePeriod; private Double workingHours; }
    @Data static class HolidayRequest { private String name; private LocalDate date; private String description; private Boolean isRecurring; }
    @Data static class LeaveTypeRequest { private String name; private Integer maxDays; private Integer carryoverDays; private Boolean isPaid; private String description; }
}
