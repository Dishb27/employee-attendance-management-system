package com.attendance.service.impl;

import com.attendance.entity.Attendance;
import com.attendance.entity.Employee;
import com.attendance.entity.Leave;
import com.attendance.entity.Overtime;
import com.attendance.enums.AttendanceStatus;
import com.attendance.exception.AppException;
import com.attendance.repository.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRepository leaveRepository;
    private final OvertimeRepository overtimeRepository;

    public byte[] generateDailyAttendanceExcel(LocalDate date) {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Daily Attendance - " + date);

            // Header styles
            CellStyle headerStyle = createHeaderStyle(wb);
            CellStyle dataStyle = createDataStyle(wb);

            // Title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Daily Attendance Report - " + date.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy")));
            titleCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            // Column headers
            String[] headers = {"#", "Employee ID", "Name", "Department", "Check In", "Check Out", "Status", "Working Hours"};
            Row headerRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }

            // Data rows
            List<Attendance> records = attendanceRepository.findByDateOrderByEmployee_FirstNameAsc(date);
            int rowNum = 3;
            for (Attendance a : records) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(rowNum - 3);
                row.createCell(1).setCellValue(a.getEmployee().getUser().getEmployeeId());
                row.createCell(2).setCellValue(a.getEmployee().getFullName());
                row.createCell(3).setCellValue(a.getEmployee().getDepartment() != null ? a.getEmployee().getDepartment().getName() : "N/A");
                row.createCell(4).setCellValue(a.getCheckIn() != null ? a.getCheckIn().toString() : "-");
                row.createCell(5).setCellValue(a.getCheckOut() != null ? a.getCheckOut().toString() : "-");
                row.createCell(6).setCellValue(a.getStatus().name());
                row.createCell(7).setCellValue(a.getWorkingHours() != null ? a.getWorkingHours() : 0);

                for (int i = 0; i < 8; i++) row.getCell(i).setCellStyle(dataStyle);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new AppException("Failed to generate report: " + e.getMessage());
        }
    }

    public byte[] generateMonthlyAttendanceExcel(int year, int month) {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Monthly Report");
            CellStyle headerStyle = createHeaderStyle(wb);
            CellStyle dataStyle = createDataStyle(wb);

            LocalDate from = LocalDate.of(year, month, 1);
            LocalDate to = from.withDayOfMonth(from.lengthOfMonth());

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Monthly Attendance Report - " + from.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
            titleCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            String[] headers = {"Employee ID", "Name", "Department", "Present", "Absent", "Late", "On Leave", "Total Hours"};
            Row headerRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4500);
            }

            List<Employee> employees = employeeRepository.findAll();
            int rowNum = 3;
            for (Employee emp : employees) {
                List<Attendance> records = attendanceRepository.findByEmployeeIdAndDateBetweenOrderByDate(emp.getId(), from, to);
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(emp.getUser().getEmployeeId());
                row.createCell(1).setCellValue(emp.getFullName());
                row.createCell(2).setCellValue(emp.getDepartment() != null ? emp.getDepartment().getName() : "N/A");
                row.createCell(3).setCellValue(records.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count());
                row.createCell(4).setCellValue(records.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count());
                row.createCell(5).setCellValue(records.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count());
                row.createCell(6).setCellValue(records.stream().filter(a -> a.getStatus() == AttendanceStatus.ON_LEAVE).count());
                row.createCell(7).setCellValue(records.stream().filter(a -> a.getWorkingHours() != null).mapToDouble(Attendance::getWorkingHours).sum());
                for (int i = 0; i < 8; i++) row.getCell(i).setCellStyle(dataStyle);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new AppException("Failed to generate report: " + e.getMessage());
        }
    }

    public byte[] generateLeaveReportExcel(int year) {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Leave Report");
            CellStyle headerStyle = createHeaderStyle(wb);
            CellStyle dataStyle = createDataStyle(wb);

            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("Leave Utilization Report - " + year);
            titleRow.getCell(0).setCellStyle(headerStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            String[] headers = {"Employee ID", "Name", "Department", "Leave Type", "From", "To", "Days", "Status"};
            Row headerRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell c = headerRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }

            LocalDate from = LocalDate.of(year, 1, 1);
            LocalDate to = LocalDate.of(year, 12, 31);
            List<Leave> leaves = leaveRepository.findByDateBetweenOrderByDateAsc(from, to);

            int rowNum = 3;
            for (Leave l : leaves) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(l.getEmployee().getUser().getEmployeeId());
                row.createCell(1).setCellValue(l.getEmployee().getFullName());
                row.createCell(2).setCellValue(l.getEmployee().getDepartment() != null ? l.getEmployee().getDepartment().getName() : "N/A");
                row.createCell(3).setCellValue(l.getLeaveType().getName());
                row.createCell(4).setCellValue(l.getFromDate().toString());
                row.createCell(5).setCellValue(l.getToDate().toString());
                row.createCell(6).setCellValue(l.getTotalDays());
                row.createCell(7).setCellValue(l.getStatus().name());
                for (int i = 0; i < 8; i++) row.getCell(i).setCellStyle(dataStyle);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new AppException("Failed to generate report: " + e.getMessage());
        }
    }

    public byte[] generateOvertimeReportExcel(int year, int month) {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Overtime Report");
            CellStyle headerStyle = createHeaderStyle(wb);
            CellStyle dataStyle = createDataStyle(wb);

            LocalDate from = LocalDate.of(year, month, 1);
            LocalDate to = from.withDayOfMonth(from.lengthOfMonth());

            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("Overtime Report - " + from.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
            titleRow.getCell(0).setCellStyle(headerStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

            String[] headers = {"Employee ID", "Name", "Date", "Start Time", "End Time", "Hours", "Status"};
            Row headerRow = sheet.createRow(2);
            for (int i = 0; i < headers.length; i++) {
                Cell c = headerRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 4000);
            }

            List<Overtime> overtimes = overtimeRepository.findAll().stream()
                    .filter(o -> !o.getDate().isBefore(from) && !o.getDate().isAfter(to))
                    .toList();

            int rowNum = 3;
            for (Overtime o : overtimes) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(o.getEmployee().getUser().getEmployeeId());
                row.createCell(1).setCellValue(o.getEmployee().getFullName());
                row.createCell(2).setCellValue(o.getDate().toString());
                row.createCell(3).setCellValue(o.getStartTime() != null ? o.getStartTime().toString() : "-");
                row.createCell(4).setCellValue(o.getEndTime() != null ? o.getEndTime().toString() : "-");
                row.createCell(5).setCellValue(o.getHours() != null ? o.getHours() : 0);
                row.createCell(6).setCellValue(o.getStatus().name());
                for (int i = 0; i < 7; i++) row.getCell(i).setCellStyle(dataStyle);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new AppException("Failed to generate report: " + e.getMessage());
        }
    }

    private CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDataStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}
