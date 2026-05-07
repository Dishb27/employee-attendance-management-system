package com.attendance.config;

import com.attendance.entity.*;
import com.attendance.enums.Role;
import com.attendance.enums.UserStatus;
import com.attendance.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final ShiftRepository shiftRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initDepartments();
        initShifts();
        initLeaveTypes();
        initAdminUser();
    }

    private void initDepartments() {
        if (departmentRepository.count() == 0) {
            departmentRepository.save(Department.builder().name("Engineering").description("Software Development").build());
            departmentRepository.save(Department.builder().name("Human Resources").description("HR Department").build());
            departmentRepository.save(Department.builder().name("Finance").description("Accounts & Payroll").build());
            departmentRepository.save(Department.builder().name("Operations").description("Operations").build());
            log.info("Default departments created");
        }
    }

    private void initShifts() {
        if (shiftRepository.count() == 0) {
            shiftRepository.save(Shift.builder().name("Morning").startTime(LocalTime.of(9,0)).endTime(LocalTime.of(17,0)).workingHours(8.0).gracePeriod(15).build());
            shiftRepository.save(Shift.builder().name("Evening").startTime(LocalTime.of(14,0)).endTime(LocalTime.of(22,0)).workingHours(8.0).gracePeriod(15).build());
            shiftRepository.save(Shift.builder().name("Night").startTime(LocalTime.of(22,0)).endTime(LocalTime.of(6,0)).workingHours(8.0).gracePeriod(15).build());
            shiftRepository.save(Shift.builder().name("Flexible").startTime(LocalTime.of(8,0)).endTime(LocalTime.of(18,0)).workingHours(8.0).gracePeriod(30).build());
            log.info("Default shifts created");
        }
    }

    private void initLeaveTypes() {
        if (leaveTypeRepository.count() == 0) {
            leaveTypeRepository.save(LeaveType.builder().name("Annual").maxDays(18).carryoverDays(5).isPaid(true).description("Annual paid leave").build());
            leaveTypeRepository.save(LeaveType.builder().name("Casual").maxDays(7).carryoverDays(0).isPaid(true).description("Casual leave").build());
            leaveTypeRepository.save(LeaveType.builder().name("Sick").maxDays(14).carryoverDays(0).isPaid(true).description("Medical/sick leave").build());
            leaveTypeRepository.save(LeaveType.builder().name("Emergency").maxDays(3).carryoverDays(0).isPaid(true).description("Emergency leave").build());
            log.info("Default leave types created");
        }
    }

    private void initAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .employeeId("EMP0001")
                    .username("admin")
                    .email("admin@company.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .status(UserStatus.ACTIVE)
                    .emailVerified(true)
                    .build();
            userRepository.save(admin);

            Department hrDept = departmentRepository.findByName("Human Resources").orElse(null);
            Employee emp = Employee.builder()
                    .user(admin)
                    .firstName("System")
                    .lastName("Administrator")
                    .designation("System Admin")
                    .joinDate(LocalDate.now())
                    .department(hrDept)
                    .build();
            employeeRepository.save(emp);

            log.info("Default admin user created -> username: admin, password: Admin@123");
        }
    }
}
