package com.example.bankingdemo.service;

import com.example.bankingdemo.Entity.Cards;
import com.example.bankingdemo.Entity.Transaction;
import com.example.bankingdemo.Service.CardService;
import com.example.bankingdemo.Service.Impl.TransactionServiceImpl;
import com.example.bankingdemo.dto.TransactionDto;
import com.example.bankingdemo.mapper.TransactionMapper;
import com.example.bankingdemo.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CardService cardService;

    private TransactionServiceImpl transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionServiceImpl(
                transactionRepository,
                new TransactionMapper(),
                cardService
        );
    }

    @Test
    void createTransactionThrowsWhenTransactionIsNull() {
        assertThrows(IllegalArgumentException.class, () -> transactionService.createTransaction(null));
    }

    @Test
    void createTransactionThrowsWhenCardIdIsMissing() {
        Transaction transaction = new Transaction();
        transaction.setCard(new Cards());

        assertThrows(IllegalArgumentException.class, () -> transactionService.createTransaction(transaction));
    }

    @Test
    void createTransactionThrowsWhenAmountIsNotPositive() {
        Transaction transaction = validCreditTransaction();
        transaction.setAmount(BigDecimal.ZERO);
        when(cardService.getCardEntityById(10L)).thenReturn(card(10L));

        assertThrows(IllegalArgumentException.class, () -> transactionService.createTransaction(transaction));
    }

    @Test
    void createTransactionThrowsWhenCreditBalanceDecreases() {
        Transaction transaction = validCreditTransaction();
        transaction.setBalanceBefore(new BigDecimal("100.00"));
        transaction.setBalanceAfter(new BigDecimal("90.00"));
        when(cardService.getCardEntityById(10L)).thenReturn(card(10L));

        assertThrows(IllegalArgumentException.class, () -> transactionService.createTransaction(transaction));
    }

    @Test
    void createTransactionThrowsWhenDebitBalanceIncreases() {
        Transaction transaction = validDebitTransaction();
        transaction.setBalanceBefore(new BigDecimal("100.00"));
        transaction.setBalanceAfter(new BigDecimal("120.00"));
        when(cardService.getCardEntityById(10L)).thenReturn(card(10L));

        assertThrows(IllegalArgumentException.class, () -> transactionService.createTransaction(transaction));
    }

    @Test
    void createTransactionSavesAndReturnsMappedDtoForValidCredit() {
        Cards resolvedCard = card(10L);
        Transaction transaction = validCreditTransaction();
        when(cardService.getCardEntityById(10L)).thenReturn(resolvedCard);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction saved = invocation.getArgument(0);
            saved.setId(99L);
            return saved;
        });
        TransactionDto actual = transactionService.createTransaction(transaction);

        ArgumentCaptor<Transaction> savedCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(savedCaptor.capture());
        assertSame(resolvedCard, savedCaptor.getValue().getCard());
        assertEquals(99L, actual.getId());
        assertEquals("CREDIT", actual.getTransactionType());
    }

    @Test
    void getBalanceAtDateThrowsWhenNoTransactionFound() {
        LocalDateTime now = LocalDateTime.now();
        when(cardService.getCardEntityById(10L)).thenReturn(card(10L));
        when(transactionRepository.findLatestByCardIdAndDate(eq(10L), eq(now))).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> transactionService.getBalanceAtDate(10L, now));
    }

    @Test
    void getTotalCreditAmountReturnsZeroWhenRepositoryReturnsNull() {
        when(cardService.getCardEntityById(10L)).thenReturn(card(10L));
        when(transactionRepository.sumCreditAmountByCardId(10L)).thenReturn(null);

        BigDecimal total = transactionService.getTotalCreditAmount(10L);

        assertNotNull(total);
        assertEquals(BigDecimal.ZERO, total);
    }

    private static Cards card(Long id) {
        Cards card = new Cards();
        card.setId(id);
        return card;
    }

    private static Transaction validCreditTransaction() {
        Transaction transaction = new Transaction();
        transaction.setCard(card(10L));
        transaction.setTransactionType("CREDIT");
        transaction.setAmount(new BigDecimal("25.00"));
        transaction.setBalanceBefore(new BigDecimal("100.00"));
        transaction.setBalanceAfter(new BigDecimal("125.00"));
        return transaction;
    }

    private static Transaction validDebitTransaction() {
        Transaction transaction = new Transaction();
        transaction.setCard(card(10L));
        transaction.setTransactionType("DEBIT");
        transaction.setAmount(new BigDecimal("25.00"));
        transaction.setBalanceBefore(new BigDecimal("100.00"));
        transaction.setBalanceAfter(new BigDecimal("75.00"));
        return transaction;
    }
}
