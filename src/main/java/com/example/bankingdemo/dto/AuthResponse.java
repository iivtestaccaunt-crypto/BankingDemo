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
    private String firstName;
    private String lastName;
    private String email;
    private String message;

    public AuthResponse(String message) {
        this.message = message;
        this.token = null;
        this.refreshToken = null;
        this.userId = null;
        this.role = null;
    }
}
