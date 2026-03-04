package com.example.bankingdemo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardDto {
    private Long id;
    private String pnfl;
    private String hisobRaqam;
    private Long customerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
