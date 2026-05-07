package com.attendance.util;

import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class AttendanceScheduler {

    private static final Logger log = LoggerFactory.getLogger(AttendanceScheduler.class);
    private final AttendanceService attendanceService;

    /**
     * Runs every night at 11:59 PM to mark employees who haven't checked in as ABSENT.
     */
    @Scheduled(cron = "0 59 23 * * MON-FRI")
    public void autoMarkAbsentees() {
        log.info("Running auto-absent marking for {}", LocalDate.now());
        attendanceService.autoMarkAbsentees(LocalDate.now());
    }
}
