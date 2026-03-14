package com.example.bankingdemo.controller;

import com.example.bankingdemo.Service.TransactionService;
import com.example.bankingdemo.dto.TransactionDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TransactionControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Test
    void getTransactionByIdReturnsForbiddenWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/transactions/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getTransactionByIdReturns200ForAllowedRole() throws Exception {
        TransactionDto dto = TransactionDto.builder()
                .id(1L)
                .cardId(10L)
                .transactionType("CREDIT")
                .amount(new BigDecimal("12.50"))
                .build();
        when(transactionService.getTransactionById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cardId").value(10))
                .andExpect(jsonPath("$.transactionType").value("CREDIT"));
    }

    @Test
    @WithMockUser(roles = "GUEST")
    void getTransactionByIdReturnsForbiddenForDisallowedRole() throws Exception {
        mockMvc.perform(get("/api/transactions/1"))
                .andExpect(status().isForbidden());
    }
}
