package com.attendance.service.impl;

import com.attendance.dto.EmployeeDto;
import com.attendance.entity.*;
import com.attendance.enums.Role;
import com.attendance.enums.UserStatus;
import com.attendance.exception.AppException;
import com.attendance.repository.*;
import com.attendance.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final ShiftRepository shiftRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public EmployeeDto.Response createEmployee(EmployeeDto.CreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException("Email already registered");
        }

        long count = userRepository.count() + 1;
        String empId = String.format("EMP%04d", count);

        User user = User.builder()
                .employeeId(empId)
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : Role.EMPLOYEE)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .build();
        userRepository.save(user);

        Employee.EmployeeBuilder builder = Employee.builder()
                .user(user)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .designation(request.getDesignation())
                .joinDate(request.getJoinDate())
                .phone(request.getPhone())
                .address(request.getAddress());

        if (request.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new AppException("Department not found"));
            builder.department(dept);
        }
        if (request.getShiftId() != null) {
            Shift shift = shiftRepository.findById(request.getShiftId())
                    .orElseThrow(() -> new AppException("Shift not found"));
            builder.shift(shift);
        }

        return toResponse(employeeRepository.save(builder.build()));
    }

    @Override
    @Transactional
    public EmployeeDto.Response updateEmployee(Long id, EmployeeDto.UpdateRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new AppException("Employee not found"));

        if (request.getFirstName() != null) employee.setFirstName(request.getFirstName());
        if (request.getLastName() != null) employee.setLastName(request.getLastName());
        if (request.getDesignation() != null) employee.setDesignation(request.getDesignation());
        if (request.getPhone() != null) employee.setPhone(request.getPhone());
        if (request.getAddress() != null) employee.setAddress(request.getAddress());

        if (request.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new AppException("Department not found"));
            employee.setDepartment(dept);
        }
        if (request.getShiftId() != null) {
            Shift shift = shiftRepository.findById(request.getShiftId())
                    .orElseThrow(() -> new AppException("Shift not found"));
            employee.setShift(shift);
        }
        if (request.getStatus() != null) {
            employee.getUser().setStatus(request.getStatus());
            userRepository.save(employee.getUser());
        }

        return toResponse(employeeRepository.save(employee));
    }

    @Override
    public EmployeeDto.Response getEmployeeById(Long id) {
        return toResponse(employeeRepository.findById(id)
                .orElseThrow(() -> new AppException("Employee not found")));
    }

    @Override
    public EmployeeDto.Response getEmployeeByUserId(Long userId) {
        return toResponse(employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException("Employee not found")));
    }

    @Override
    public List<EmployeeDto.Response> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<EmployeeDto.Response> getEmployeesByDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<EmployeeDto.Summary> searchEmployees(String query) {
        return employeeRepository.searchEmployees(query).stream().map(e -> {
            EmployeeDto.Summary s = new EmployeeDto.Summary();
            s.setId(e.getId());
            s.setFullName(e.getFullName());
            s.setDesignation(e.getDesignation());
            s.setDepartmentName(e.getDepartment() != null ? e.getDepartment().getName() : null);
            s.setEmail(e.getUser().getEmail());
            s.setStatus(e.getUser().getStatus().name());
            return s;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new AppException("Employee not found"));
        employee.getUser().setStatus(UserStatus.INACTIVE);
        userRepository.save(employee.getUser());
    }

    public EmployeeDto.Response toResponse(Employee e) {
        EmployeeDto.Response r = new EmployeeDto.Response();
        r.setId(e.getId());
        r.setEmployeeId(e.getUser().getEmployeeId());
        r.setUsername(e.getUser().getUsername());
        r.setEmail(e.getUser().getEmail());
        r.setFirstName(e.getFirstName());
        r.setLastName(e.getLastName());
        r.setFullName(e.getFullName());
        r.setDesignation(e.getDesignation());
        r.setJoinDate(e.getJoinDate());
        r.setPhone(e.getPhone());
        r.setAddress(e.getAddress());
        r.setRole(e.getUser().getRole().name());
        r.setStatus(e.getUser().getStatus().name());
        r.setCreatedAt(e.getCreatedAt());
        if (e.getDepartment() != null) {
            r.setDepartmentId(e.getDepartment().getId());
            r.setDepartmentName(e.getDepartment().getName());
        }
        if (e.getShift() != null) {
            r.setShiftId(e.getShift().getId());
            r.setShiftName(e.getShift().getName());
        }
        return r;
    }
}
