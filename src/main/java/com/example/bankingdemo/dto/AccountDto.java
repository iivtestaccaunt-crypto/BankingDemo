package com.example.bankingdemo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountDto {
    private Long id;
    private String pnfl;
    private String accountHolderName;
    private BigDecimal balance;
    private Long customerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
