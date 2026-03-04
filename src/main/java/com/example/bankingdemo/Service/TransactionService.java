package com.example.bankingdemo.Service;

import com.example.bankingdemo.Entity.Transaction;
import com.example.bankingdemo.dto.TransactionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface TransactionService {

    TransactionDto createTransaction(Transaction transaction);

    TransactionDto getTransactionById(Long id);

    Page<TransactionDto> getTransactionsByCardId(Long cardId, Pageable pageable);

    Page<TransactionDto> getTransactionsByCardIdAndType(Long cardId, String type, Pageable pageable);

    Page<TransactionDto> getTransactionsByCardIdAndCreatedAtBetween(
            Long cardId, LocalDateTime from, LocalDateTime to, Pageable pageable);

    BigDecimal getTotalCreditAmount(Long cardId);

    BigDecimal getTotalDebitAmount(Long cardId);

    BigDecimal getBalanceAtDate(Long cardId, LocalDateTime date);

    BigDecimal getBalanceAtTime(Long cardId, LocalDateTime time);

    Long getCountByCardId(Long cardId);
}
