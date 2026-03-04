package com.example.bankingdemo.controller;

import com.example.bankingdemo.Service.TransactionService;
import com.example.bankingdemo.dto.TransactionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transactions", description = "Transaction management")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID")
    public ResponseEntity<TransactionDto> getTransactionById(@PathVariable Long id) {
        TransactionDto transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }

    @GetMapping("/card/{cardId}")
    @Operation(summary = "Get all transactions by card ID")
    public ResponseEntity<Page<TransactionDto>> getTransactionsByCardId(
            @PathVariable Long cardId,
            Pageable pageable) {
        Page<TransactionDto> transactions = transactionService.getTransactionsByCardId(cardId, pageable);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/card/{cardId}/type/{type}")
    @Operation(summary = "Get transactions by card ID and type (DEBIT/CREDIT)")
    public ResponseEntity<Page<TransactionDto>> getTransactionsByCardIdAndType(
            @PathVariable Long cardId,
            @PathVariable String type,
            Pageable pageable) {
        Page<TransactionDto> transactions = transactionService.getTransactionsByCardIdAndType(cardId, type, pageable);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/card/{cardId}/range")
    @Operation(summary = "Get transactions by card ID and date range")
    public ResponseEntity<Page<TransactionDto>> getTransactionsByCardIdAndDateRange(
            @PathVariable Long cardId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Pageable pageable) {
        Page<TransactionDto> transactions = transactionService.getTransactionsByCardIdAndCreatedAtBetween(cardId, from, to, pageable);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/card/{cardId}/total-credit")
    @Operation(summary = "Get total credit amount for a card")
    public ResponseEntity<BigDecimal> getTotalCreditAmount(@PathVariable Long cardId) {
        BigDecimal total = transactionService.getTotalCreditAmount(cardId);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/card/{cardId}/total-debit")
    @Operation(summary = "Get total debit amount for a card")
    public ResponseEntity<BigDecimal> getTotalDebitAmount(@PathVariable Long cardId) {
        BigDecimal total = transactionService.getTotalDebitAmount(cardId);
        return ResponseEntity.ok(total);
    }
}

