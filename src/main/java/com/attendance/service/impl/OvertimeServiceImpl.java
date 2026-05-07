package com.attendance.service.impl;

import com.attendance.dto.OvertimeDto;
import com.attendance.entity.*;
import com.attendance.enums.OvertimeStatus;
import com.attendance.exception.AppException;
import com.attendance.repository.*;
import com.attendance.service.EmailService;
import com.attendance.service.OvertimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OvertimeServiceImpl implements OvertimeService {

    private final OvertimeRepository overtimeRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public OvertimeDto.Response submitOvertime(Long employeeId, OvertimeDto.Request request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new AppException("Employee not found"));

        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new AppException("End time must be after start time");
        }

        double hours = Duration.between(request.getStartTime(), request.getEndTime()).toMinutes() / 60.0;

        Overtime overtime = Overtime.builder()
                .employee(employee)
                .date(request.getDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .hours(Math.round(hours * 100.0) / 100.0)
                .justification(request.getJustification())
                .status(OvertimeStatus.PENDING)
                .build();

        return toResponse(overtimeRepository.save(overtime));
    }

    @Override
    @Transactional
    public OvertimeDto.Response approveOvertime(Long overtimeId, Long approverId, OvertimeDto.ApprovalRequest request) {
        Overtime overtime = overtimeRepository.findById(overtimeId)
                .orElseThrow(() -> new AppException("Overtime record not found"));

        if (overtime.getStatus() != OvertimeStatus.PENDING) {
            throw new AppException("Overtime is not in pending state");
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new AppException("Approver not found"));

        overtime.setStatus(request.getStatus());
        overtime.setApprover(approver);
        overtime.setApproverRemarks(request.getRemarks());

        Overtime saved = overtimeRepository.save(overtime);

        try {
            emailService.sendOvertimeStatusEmail(
                    overtime.getEmployee().getUser().getEmail(),
                    overtime.getEmployee().getFullName(),
                    overtime.getDate().toString(),
                    request.getStatus().name()
            );
        } catch (Exception e) { /* ignore */ }

        return toResponse(saved);
    }

    @Override
    public List<OvertimeDto.Response> getEmployeeOvertimes(Long employeeId) {
        return overtimeRepository.findByEmployeeIdOrderByDateDesc(employeeId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<OvertimeDto.Response> getPendingOvertimes() {
        return overtimeRepository.findByStatusOrderByDateDesc(OvertimeStatus.PENDING)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private OvertimeDto.Response toResponse(Overtime o) {
        OvertimeDto.Response r = new OvertimeDto.Response();
        r.setId(o.getId());
        r.setEmployeeId(o.getEmployee().getId());
        r.setEmployeeName(o.getEmployee().getFullName());
        r.setDate(o.getDate());
        r.setStartTime(o.getStartTime());
        r.setEndTime(o.getEndTime());
        r.setHours(o.getHours());
        r.setJustification(o.getJustification());
        r.setStatus(o.getStatus());
        if (o.getApprover() != null) r.setApproverName(o.getApprover().getUsername());
        r.setApproverRemarks(o.getApproverRemarks());
        r.setCreatedAt(o.getCreatedAt());
        return r;
    }
}
