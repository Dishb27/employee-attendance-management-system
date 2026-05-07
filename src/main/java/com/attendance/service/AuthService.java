package com.attendance.service;

import com.attendance.dto.AuthDto;

public interface AuthService {
    AuthDto.JwtResponse login(AuthDto.LoginRequest request);
    void register(AuthDto.RegisterRequest request);
    void verifyEmail(String token);
    void requestPasswordReset(String email);
    void resetPassword(AuthDto.PasswordChangeRequest request);
    AuthDto.JwtResponse refreshToken(String refreshToken);
}
