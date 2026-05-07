package com.attendance.service;

import com.attendance.dto.OvertimeDto;

import java.util.List;

public interface OvertimeService {
    OvertimeDto.Response submitOvertime(Long employeeId, OvertimeDto.Request request);
    OvertimeDto.Response approveOvertime(Long overtimeId, Long approverId, OvertimeDto.ApprovalRequest request);
    List<OvertimeDto.Response> getEmployeeOvertimes(Long employeeId);
    List<OvertimeDto.Response> getPendingOvertimes();
}
