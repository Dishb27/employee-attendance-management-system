package com.attendance.service.impl;

import com.attendance.dto.LeaveDto;
import com.attendance.entity.*;
import com.attendance.enums.LeaveStatus;
import com.attendance.exception.AppException;
import com.attendance.repository.*;
import com.attendance.service.EmailService;
import com.attendance.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public LeaveDto.Response applyLeave(Long employeeId, LeaveDto.Request request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new AppException("Employee not found"));

        LeaveType leaveType = leaveTypeRepository.findById(request.getLeaveTypeId())
                .orElseThrow(() -> new AppException("Leave type not found"));

        if (request.getToDate().isBefore(request.getFromDate())) {
            throw new AppException("To date must be after from date");
        }

        int requestedDays = (int) ChronoUnit.DAYS.between(request.getFromDate(), request.getToDate()) + 1;

        // Check balance
        int year = request.getFromDate().getYear();
        Integer usedDays = leaveRepository.sumApprovedDays(employeeId, leaveType.getId(), year);
        int used = usedDays != null ? usedDays : 0;
        if (used + requestedDays > leaveType.getMaxDays()) {
            throw new AppException("Insufficient leave balance. Available: " + (leaveType.getMaxDays() - used) + " days");
        }

        Leave leave = Leave.builder()
                .employee(employee)
                .leaveType(leaveType)
                .fromDate(request.getFromDate())
                .toDate(request.getToDate())
                .totalDays(requestedDays)
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .build();

        return toResponse(leaveRepository.save(leave));
    }

    @Override
    @Transactional
    public LeaveDto.Response approveLeave(Long leaveId, Long approverId, LeaveDto.ApprovalRequest request) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new AppException("Leave not found"));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new AppException("Leave is not in pending state");
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new AppException("Approver not found"));

        leave.setStatus(request.getStatus());
        leave.setApprover(approver);
        leave.setApproverRemarks(request.getRemarks());
        leave.setApprovedAt(LocalDateTime.now());

        Leave saved = leaveRepository.save(leave);

        // Send notification
        try {
            emailService.sendLeaveStatusEmail(
                    leave.getEmployee().getUser().getEmail(),
                    leave.getEmployee().getFullName(),
                    leave.getLeaveType().getName(),
                    request.getStatus().name(),
                    request.getRemarks()
            );
        } catch (Exception e) { /* ignore */ }

        return toResponse(saved);
    }

    @Override
    @Transactional
    public LeaveDto.Response cancelLeave(Long leaveId, Long employeeId) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new AppException("Leave not found"));

        if (!leave.getEmployee().getId().equals(employeeId)) {
            throw new AppException("Unauthorized");
        }

        if (leave.getStatus() == LeaveStatus.APPROVED && leave.getFromDate().isBefore(java.time.LocalDate.now())) {
            throw new AppException("Cannot cancel a past leave");
        }

        leave.setStatus(LeaveStatus.CANCELLED);
        return toResponse(leaveRepository.save(leave));
    }

    @Override
    public List<LeaveDto.Response> getEmployeeLeaves(Long employeeId) {
        return leaveRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<LeaveDto.Response> getPendingLeaves() {
        return leaveRepository.findByStatusOrderByCreatedAtDesc(LeaveStatus.PENDING)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<LeaveDto.BalanceResponse> getLeaveBalances(Long employeeId) {
        int year = java.time.LocalDate.now().getYear();
        return leaveTypeRepository.findAll().stream().map(type -> {
            Integer used = leaveRepository.sumApprovedDays(employeeId, type.getId(), year);
            int usedDays = used != null ? used : 0;
            LeaveDto.BalanceResponse b = new LeaveDto.BalanceResponse();
            b.setLeaveTypeId(type.getId());
            b.setLeaveTypeName(type.getName());
            b.setMaxDays(type.getMaxDays());
            b.setUsedDays(usedDays);
            b.setRemainingDays(type.getMaxDays() - usedDays);
            return b;
        }).collect(Collectors.toList());
    }

    @Override
    public LeaveDto.Response getLeaveById(Long leaveId) {
        return toResponse(leaveRepository.findById(leaveId)
                .orElseThrow(() -> new AppException("Leave not found")));
    }

    public LeaveDto.Response toResponse(Leave l) {
        LeaveDto.Response r = new LeaveDto.Response();
        r.setId(l.getId());
        r.setEmployeeId(l.getEmployee().getId());
        r.setEmployeeName(l.getEmployee().getFullName());
        r.setLeaveTypeName(l.getLeaveType().getName());
        r.setFromDate(l.getFromDate());
        r.setToDate(l.getToDate());
        r.setTotalDays(l.getTotalDays());
        r.setReason(l.getReason());
        r.setStatus(l.getStatus());
        if (l.getApprover() != null) r.setApproverName(l.getApprover().getUsername());
        r.setApproverRemarks(l.getApproverRemarks());
        r.setApprovedAt(l.getApprovedAt());
        r.setCreatedAt(l.getCreatedAt());
        return r;
    }
}
