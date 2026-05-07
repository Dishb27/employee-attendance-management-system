package com.attendance.service;

import com.attendance.dto.LeaveDto;

import java.util.List;

public interface LeaveService {
    LeaveDto.Response applyLeave(Long employeeId, LeaveDto.Request request);
    LeaveDto.Response approveLeave(Long leaveId, Long approverId, LeaveDto.ApprovalRequest request);
    LeaveDto.Response cancelLeave(Long leaveId, Long employeeId);
    List<LeaveDto.Response> getEmployeeLeaves(Long employeeId);
    List<LeaveDto.Response> getPendingLeaves();
    List<LeaveDto.BalanceResponse> getLeaveBalances(Long employeeId);
    LeaveDto.Response getLeaveById(Long leaveId);
}
