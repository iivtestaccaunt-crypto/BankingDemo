package com.example.bankingdemo.controller;

import com.example.bankingdemo.Service.UserService;
import com.example.bankingdemo.dto.AuthRequest;
import com.example.bankingdemo.dto.AuthResponse;
import com.example.bankingdemo.dto.RefreshTokenRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    void loginReturns200ForValidRequest() throws Exception {
        AuthResponse response = AuthResponse.builder()
                .token("access-token")
                .refreshToken("refresh-token")
                .userId(1L)
                .role("USER")
                .build();
        when(userService.login(any(AuthRequest.class))).thenReturn(response);

        AuthRequest request = AuthRequest.builder()
                .email("user@gmail.com")
                .password("secret")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("access-token"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void loginReturns400ForInvalidPayload() throws Exception {
        AuthRequest request = AuthRequest.builder()
                .email("")
                .password("")
                .build();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refreshTokenReturns401WhenServiceReturnsNoToken() throws Exception {
        when(userService.refreshToken(any(RefreshTokenRequest.class)))
                .thenReturn(new AuthResponse("Invalid refresh token"));

        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken("bad-token")
                .build();

        mockMvc.perform(post("/api/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    void refreshTokenReturns200WhenServiceReturnsToken() throws Exception {
        AuthResponse response = AuthResponse.builder()
                .token("new-access")
                .refreshToken("new-refresh")
                .userId(1L)
                .role("USER")
                .build();
        when(userService.refreshToken(any(RefreshTokenRequest.class))).thenReturn(response);

        RefreshTokenRequest request = RefreshTokenRequest.builder()
                .refreshToken("valid-refresh")
                .build();

        mockMvc.perform(post("/api/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("new-access"))
                .andExpect(jsonPath("$.refreshToken").value("new-refresh"));
    }
}
