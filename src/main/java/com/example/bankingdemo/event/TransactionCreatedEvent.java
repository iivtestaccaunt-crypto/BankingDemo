package com.example.bankingdemo.event;

import java.math.BigDecimal;

public record TransactionCreatedEvent(
        Long cardId,
        String transactionType,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        String description
) {}
