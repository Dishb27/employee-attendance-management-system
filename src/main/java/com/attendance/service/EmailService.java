package com.attendance.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.name}")
    private String appName;

    @Async
    public void sendVerificationEmail(String to, String token) {
        String subject = "Email Verification - " + appName;
        String link = baseUrl + "/api/auth/verify-email?token=" + token;
        String html = "<h3>Welcome to " + appName + "</h3>" +
                "<p>Please click the link below to verify your email:</p>" +
                "<a href='" + link + "'>Verify Email</a>";
        sendEmail(to, subject, html);
    }

    @Async
    public void sendPasswordResetEmail(String to, String token) {
        String subject = "Password Reset - " + appName;
        String link = baseUrl + "/reset-password?token=" + token;
        String html = "<h3>Password Reset Request</h3>" +
                "<p>Click the link below to reset your password (valid for 1 hour):</p>" +
                "<a href='" + link + "'>Reset Password</a>";
        sendEmail(to, subject, html);
    }

    @Async
    public void sendLeaveStatusEmail(String to, String employeeName, String leaveType, String status, String remarks) {
        String subject = "Leave Request " + status + " - " + appName;
        String html = "<h3>Leave Request Update</h3>" +
                "<p>Dear " + employeeName + ",</p>" +
                "<p>Your <b>" + leaveType + "</b> leave request has been <b>" + status + "</b>.</p>" +
                (remarks != null ? "<p>Remarks: " + remarks + "</p>" : "") +
                "<p>Please log in to " + appName + " for more details.</p>";
        sendEmail(to, subject, html);
    }

    @Async
    public void sendOvertimeStatusEmail(String to, String employeeName, String date, String status) {
        String subject = "Overtime Request " + status + " - " + appName;
        String html = "<h3>Overtime Request Update</h3>" +
                "<p>Dear " + employeeName + ",</p>" +
                "<p>Your overtime request for <b>" + date + "</b> has been <b>" + status + "</b>.</p>";
        sendEmail(to, subject, html);
    }

    private void sendEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (Exception e) {
            // Log error but don't throw - email failure shouldn't break main flow
        }
    }
}
