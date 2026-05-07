package com.attendance.service.impl;

import com.attendance.dto.AttendanceDto;
import com.attendance.entity.*;
import com.attendance.enums.AttendanceStatus;
import com.attendance.enums.LeaveStatus;
import com.attendance.exception.AppException;
import com.attendance.repository.*;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final HolidayRepository holidayRepository;
    private final LeaveRepository leaveRepository;

    @Override
    @Transactional
    public AttendanceDto.Response checkIn(Long employeeId, AttendanceDto.CheckInRequest request) {
        Employee employee = getEmployee(employeeId);
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // Check if already checked in
        if (attendanceRepository.findByEmployeeIdAndDate(employeeId, today).isPresent()) {
            throw new AppException("Already checked in today");
        }

        // Check holiday
        if (holidayRepository.existsByDate(today)) {
            throw new AppException("Today is a public holiday");
        }

        Shift shift = employee.getShift();
        AttendanceStatus status = AttendanceStatus.PRESENT;
        boolean isLate = false;
        int lateMinutes = 0;

        if (shift != null) {
            LocalTime gracefulStart = shift.getStartTime().plusMinutes(shift.getGracePeriod());
            if (now.isAfter(gracefulStart)) {
                status = AttendanceStatus.LATE;
                isLate = true;
                lateMinutes = (int) Duration.between(shift.getStartTime(), now).toMinutes();
            }
        }

        Attendance attendance = Attendance.builder()
                .employee(employee)
                .date(today)
                .checkIn(now)
                .status(status)
                .isLate(isLate)
                .lateMinutes(lateMinutes)
                .qrCheckedIn(request.isQrCode())
                .build();

        return toResponse(attendanceRepository.save(attendance));
    }

    @Override
    @Transactional
    public AttendanceDto.Response checkOut(Long employeeId) {
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceRepository.findByEmployeeIdAndDate(employeeId, today)
                .orElseThrow(() -> new AppException("No check-in record found for today"));

        if (attendance.getCheckOut() != null) {
            throw new AppException("Already checked out today");
        }

        LocalTime now = LocalTime.now();
        attendance.setCheckOut(now);

        // Calculate working hours
        double workingHours = Duration.between(attendance.getCheckIn(), now).toMinutes() / 60.0;
        attendance.setWorkingHours(Math.round(workingHours * 100.0) / 100.0);

        // Check early departure
        Employee employee = attendance.getEmployee();
        if (employee.getShift() != null) {
            LocalTime shiftEnd = employee.getShift().getEndTime();
            if (now.isBefore(shiftEnd.minusMinutes(15))) {
                attendance.setIsEarlyDeparture(true);
            }

            // Calculate overtime
            if (now.isAfter(shiftEnd)) {
                double overtimeHours = Duration.between(shiftEnd, now).toMinutes() / 60.0;
                attendance.setOvertimeHours(Math.round(overtimeHours * 100.0) / 100.0);
            }
        }

        return toResponse(attendanceRepository.save(attendance));
    }

    @Override
    public AttendanceDto.Response getTodayAttendance(Long employeeId) {
        return attendanceRepository.findByEmployeeIdAndDate(employeeId, LocalDate.now())
                .map(this::toResponse)
                .orElse(null);
    }

    @Override
    public List<AttendanceDto.Response> getEmployeeAttendance(Long employeeId, LocalDate from, LocalDate to) {
        return attendanceRepository.findByEmployeeIdAndDateBetweenOrderByDate(employeeId, from, to)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<AttendanceDto.Response> getDailyAttendance(LocalDate date) {
        return attendanceRepository.findByDateOrderByEmployee_FirstNameAsc(date)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AttendanceDto.Response correctAttendance(AttendanceDto.ManualCorrection request, Long adminId) {
        Employee employee = getEmployee(request.getEmployeeId());

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndDate(request.getEmployeeId(), request.getDate())
                .orElseGet(() -> Attendance.builder()
                        .employee(employee)
                        .date(request.getDate())
                        .build());

        if (request.getCheckIn() != null) attendance.setCheckIn(request.getCheckIn());
        if (request.getCheckOut() != null) attendance.setCheckOut(request.getCheckOut());
        if (request.getStatus() != null) attendance.setStatus(request.getStatus());
        if (request.getRemarks() != null) attendance.setRemarks(request.getRemarks());

        // Recalculate working hours
        if (attendance.getCheckIn() != null && attendance.getCheckOut() != null) {
            double hours = Duration.between(attendance.getCheckIn(), attendance.getCheckOut()).toMinutes() / 60.0;
            attendance.setWorkingHours(Math.round(hours * 100.0) / 100.0);
        }

        attendance.setCorrectedBy(adminId);
        attendance.setCorrectedAt(java.time.LocalDateTime.now());

        return toResponse(attendanceRepository.save(attendance));
    }

    @Override
    public AttendanceDto.MonthlyStats getMonthlyStats(Long employeeId, int year, int month) {
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to = from.withDayOfMonth(from.lengthOfMonth());

        List<Attendance> records = attendanceRepository.findByEmployeeIdAndDateBetweenOrderByDate(employeeId, from, to);

        AttendanceDto.MonthlyStats stats = new AttendanceDto.MonthlyStats();
        stats.setEmployeeId(employeeId);
        stats.setYear(year);
        stats.setMonth(month);

        Employee emp = getEmployee(employeeId);
        stats.setEmployeeName(emp.getFullName());

        stats.setPresentDays(records.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count());
        stats.setAbsentDays(records.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count());
        stats.setLateDays(records.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count());
        stats.setLeaveDays(records.stream().filter(a -> a.getStatus() == AttendanceStatus.ON_LEAVE).count());
        stats.setHalfDays(records.stream().filter(a -> a.getStatus() == AttendanceStatus.HALF_DAY).count());

        double totalHours = records.stream()
                .filter(a -> a.getWorkingHours() != null)
                .mapToDouble(Attendance::getWorkingHours).sum();
        stats.setTotalWorkingHours(Math.round(totalHours * 100.0) / 100.0);

        double otHours = records.stream()
                .filter(a -> a.getOvertimeHours() != null)
                .mapToDouble(Attendance::getOvertimeHours).sum();
        stats.setTotalOvertimeHours(Math.round(otHours * 100.0) / 100.0);

        return stats;
    }

    @Override
    public AttendanceDto.DailyReport getDailyReport(LocalDate date) {
        List<Attendance> records = attendanceRepository.findByDateOrderByEmployee_FirstNameAsc(date);
        long total = employeeRepository.count();

        AttendanceDto.DailyReport report = new AttendanceDto.DailyReport();
        report.setDate(date);
        report.setTotalEmployees(total);
        report.setPresent(records.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count());
        report.setAbsent(records.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count());
        report.setLate(records.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count());
        report.setOnLeave(records.stream().filter(a -> a.getStatus() == AttendanceStatus.ON_LEAVE).count());
        report.setHoliday(records.stream().filter(a -> a.getStatus() == AttendanceStatus.HOLIDAY).count());
        return report;
    }

    @Override
    @Transactional
    public void autoMarkAbsentees(LocalDate date) {
        if (holidayRepository.existsByDate(date)) return;
        if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) return;

        List<Employee> allEmployees = employeeRepository.findAll();
        List<Long> activeLeaveEmployeeIds = leaveRepository.findActiveLeavesByDate(date)
                .stream().map(l -> l.getEmployee().getId()).collect(Collectors.toList());

        for (Employee employee : allEmployees) {
            boolean alreadyMarked = attendanceRepository.findByEmployeeIdAndDate(employee.getId(), date).isPresent();
            if (!alreadyMarked) {
                AttendanceStatus status = activeLeaveEmployeeIds.contains(employee.getId())
                        ? AttendanceStatus.ON_LEAVE : AttendanceStatus.ABSENT;

                Attendance absent = Attendance.builder()
                        .employee(employee)
                        .date(date)
                        .status(status)
                        .build();
                attendanceRepository.save(absent);
            }
        }
    }

    private Employee getEmployee(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new AppException("Employee not found"));
    }

    public AttendanceDto.Response toResponse(Attendance a) {
        AttendanceDto.Response r = new AttendanceDto.Response();
        r.setId(a.getId());
        r.setEmployeeId(a.getEmployee().getId());
        r.setEmployeeName(a.getEmployee().getFullName());
        r.setDepartmentName(a.getEmployee().getDepartment() != null
                ? a.getEmployee().getDepartment().getName() : null);
        r.setDate(a.getDate());
        r.setCheckIn(a.getCheckIn());
        r.setCheckOut(a.getCheckOut());
        r.setStatus(a.getStatus());
        r.setWorkingHours(a.getWorkingHours());
        r.setOvertimeHours(a.getOvertimeHours());
        r.setIsLate(a.getIsLate());
        r.setLateMinutes(a.getLateMinutes());
        r.setIsEarlyDeparture(a.getIsEarlyDeparture());
        r.setRemarks(a.getRemarks());
        r.setQrCheckedIn(a.getQrCheckedIn());
        return r;
    }
}
