package com.attendance.service.impl;

import com.attendance.dto.AuthDto;
import com.attendance.entity.Employee;
import com.attendance.entity.User;
import com.attendance.enums.Role;
import com.attendance.enums.UserStatus;
import com.attendance.exception.AppException;
import com.attendance.repository.EmployeeRepository;
import com.attendance.repository.UserRepository;
import com.attendance.security.JwtUtils;
import com.attendance.service.AuthService;
import com.attendance.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authManager;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final EmailService emailService;

    @Override
    public AuthDto.JwtResponse login(AuthDto.LoginRequest request) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(auth);

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AppException("User not found"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AppException("Account is not active");
        }

        String token = jwtUtils.generateToken(user.getUsername());
        String refreshToken = jwtUtils.generateRefreshToken(user.getUsername());

        return new AuthDto.JwtResponse(token, refreshToken, user.getId(),
                user.getUsername(), user.getEmail(), user.getRole().name());
    }

    @Override
    @Transactional
    public void register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException("Email already registered");
        }

        String verificationToken = UUID.randomUUID().toString();
        String empId = generateEmployeeId();

        User user = User.builder()
                .employeeId(empId)
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : Role.EMPLOYEE)
                .status(UserStatus.ACTIVE)
                .emailVerified(false)
                .verificationToken(verificationToken)
                .build();

        userRepository.save(user);

        Employee employee = Employee.builder()
                .user(user)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .designation("Employee")
                .joinDate(LocalDate.now())
                .build();

        employeeRepository.save(employee);

        try {
            emailService.sendVerificationEmail(user.getEmail(), verificationToken);
        } catch (Exception e) {
            // Log but don't fail registration
        }
    }

    @Override
    @Transactional
    public void verifyEmail(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new AppException("Invalid verification token"));
        user.setEmailVerified(true);
        user.setVerificationToken(null);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException("Email not found"));
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);
        emailService.sendPasswordResetEmail(email, token);
    }

    @Override
    @Transactional
    public void resetPassword(AuthDto.PasswordChangeRequest request) {
        User user = userRepository.findByResetToken(request.getToken())
                .orElseThrow(() -> new AppException("Invalid reset token"));
        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new AppException("Reset token expired");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }

    @Override
    public AuthDto.JwtResponse refreshToken(String refreshToken) {
        if (!jwtUtils.validateToken(refreshToken)) {
            throw new AppException("Invalid refresh token");
        }
        String username = jwtUtils.getUsernameFromToken(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException("User not found"));
        String newToken = jwtUtils.generateToken(username);
        String newRefreshToken = jwtUtils.generateRefreshToken(username);
        return new AuthDto.JwtResponse(newToken, newRefreshToken, user.getId(),
                user.getUsername(), user.getEmail(), user.getRole().name());
    }

    private String generateEmployeeId() {
        long count = userRepository.count() + 1;
        return String.format("EMP%04d", count);
    }
}
