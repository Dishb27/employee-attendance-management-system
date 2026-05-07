package com.attendance.service;

import com.attendance.dto.EmployeeDto;

import java.util.List;

public interface EmployeeService {
    EmployeeDto.Response createEmployee(EmployeeDto.CreateRequest request);
    EmployeeDto.Response updateEmployee(Long id, EmployeeDto.UpdateRequest request);
    EmployeeDto.Response getEmployeeById(Long id);
    EmployeeDto.Response getEmployeeByUserId(Long userId);
    List<EmployeeDto.Response> getAllEmployees();
    List<EmployeeDto.Response> getEmployeesByDepartment(Long departmentId);
    List<EmployeeDto.Summary> searchEmployees(String query);
    void deleteEmployee(Long id);
}
