package com.example.bankingdemo.Service.Impl;

import com.example.bankingdemo.Entity.Cards;
import com.example.bankingdemo.Entity.Transaction;
import com.example.bankingdemo.Service.CardService;
import com.example.bankingdemo.Service.TransactionService;
import com.example.bankingdemo.dto.TransactionDto;
import com.example.bankingdemo.mapper.TransactionMapper;
import com.example.bankingdemo.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final CardService cardService;

    @Override
    @Transactional
    public TransactionDto createTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }

        if (transaction.getCard() == null || transaction.getCard().getId() == null) {
            throw new IllegalArgumentException("Card is required for a transaction");
        }

        Cards card = cardService.getCardEntityById(transaction.getCard().getId());
        transaction.setCard(card);

        if (transaction.getAmount() == null || transaction.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than 0");
        }

        if (transaction.getBalanceBefore() == null || transaction.getBalanceAfter() == null) {
            throw new IllegalArgumentException("Balance fields must be set");
        }

        if ("CREDIT".equals(transaction.getTransactionType())) {
            if (transaction.getBalanceAfter().compareTo(transaction.getBalanceBefore()) < 0) {
                throw new IllegalArgumentException("Balance after CREDIT cannot be less than before");
            }
        } else if ("DEBIT".equals(transaction.getTransactionType())) {
            if (transaction.getBalanceAfter().compareTo(transaction.getBalanceBefore()) > 0) {
                throw new IllegalArgumentException("Balance after DEBIT cannot be greater than before");
            }
        } else {
            throw new IllegalArgumentException("transactionType must be 'CREDIT' or 'DEBIT'");
        }

        Transaction savedTransaction = transactionRepository.save(transaction);
        return transactionMapper.toDto(savedTransaction);
    }

    @Override
    @Transactional
    public TransactionDto getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Transaction not found with id: " + id));
        return transactionMapper.toDto(transaction);
    }

    @Override
    @Transactional
    public Page<TransactionDto> getTransactionsByCardId(Long cardId, Pageable pageable) {
        cardService.getCardEntityById(cardId);
        return transactionRepository.findByCardId(cardId, pageable)
                .map(transactionMapper::toDto);
    }

    @Override
    @Transactional
    public Page<TransactionDto> getTransactionsByCardIdAndType(
            Long cardId, String type, Pageable pageable) {
        cardService.getCardEntityById(cardId);
        return transactionRepository.findByCardIdAndTransactionType(cardId, type, pageable)
                .map(transactionMapper::toDto);
    }

    @Override
    @Transactional
    public Page<TransactionDto> getTransactionsByCardIdAndCreatedAtBetween(
            Long cardId, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        cardService.getCardEntityById(cardId);
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Invalid date range");
        }
        return transactionRepository.findByCardIdAndCreatedAtBetween(cardId, from, to, pageable)
                .map(transactionMapper::toDto);
    }

    @Override
    @Transactional
    public BigDecimal getTotalCreditAmount(Long cardId) {
        cardService.getCardEntityById(cardId);
        BigDecimal sum = transactionRepository.sumCreditAmountByCardId(cardId);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    @Override
    @Transactional
    public BigDecimal getTotalDebitAmount(Long cardId) {
        cardService.getCardEntityById(cardId);
        BigDecimal sum = transactionRepository.sumDebitAmountByCardId(cardId);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    @Override
    @Transactional
    public BigDecimal getBalanceAtDate(Long cardId, LocalDateTime date) {
        cardService.getCardEntityById(cardId);
        Transaction latest = transactionRepository.findLatestByCardIdAndDate(cardId, date)
                .orElseThrow(() -> new EntityNotFoundException("No transactions found for card at given date"));
        return latest.getBalanceAfter();
    }

    @Override
    @Transactional
    public BigDecimal getBalanceAtTime(Long cardId, LocalDateTime time) {
        return getBalanceAtDate(cardId, time);
    }

    @Override
    @Transactional
    public Long getCountByCardId(Long cardId) {
        cardService.getCardEntityById(cardId);
        return transactionRepository.countByCardId(cardId);
    }
}
