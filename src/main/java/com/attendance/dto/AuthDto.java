package com.attendance.dto;

import com.attendance.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class AuthDto {

    @Data
    public static class RegisterRequest {
        @NotBlank
        private String username;
        @NotBlank
        @Size(min = 6, max = 40)
        private String password;
        @NotBlank
        @Email
        private String email;
        @NotBlank
        private String firstName;
        @NotBlank
        private String lastName;
        private Role role;
    }

    @Data
    public static class LoginRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
    }

    @Data
    public static class JwtResponse {
        private String token;
        private String refreshToken;
        private String type = "Bearer";
        private Long id;
        private String username;
        private String email;
        private String role;

        public JwtResponse(String token, String refreshToken, Long id, String username, String email, String role) {
            this.token = token;
            this.refreshToken = refreshToken;
            this.id = id;
            this.username = username;
            this.email = email;
            this.role = role;
        }
    }

    @Data
    public static class PasswordResetRequest {
        @NotBlank
        @Email
        private String email;
    }

    @Data
    public static class PasswordChangeRequest {
        @NotBlank
        private String token;
        @NotBlank
        @Size(min = 6)
        private String newPassword;
    }

    @Data
    public static class RefreshTokenRequest {
        @NotBlank
        private String refreshToken;
    }
}
