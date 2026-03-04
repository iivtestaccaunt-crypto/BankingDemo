package com.example.bankingdemo.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String refreshToken;
    private Long userId;
    private String role;
    private String message;

    // Constructor for error/success messages (no token yet)
    public AuthResponse(String message) {
        this.message = message;
        this.token = null;
        this.refreshToken = null;
        this.userId = null;
        this.role = null;
    }
}
