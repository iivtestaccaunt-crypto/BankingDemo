package com.example.bankingdemo.repository;

import com.example.bankingdemo.Entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Default JPA methods
    Page<Transaction> findByCardId(Long cardId, Pageable pageable);

    Page<Transaction> findByCardIdAndTransactionType(
            Long cardId, String transactionType, Pageable pageable);

    Page<Transaction> findByCardIdAndCreatedAtBetween(
            Long cardId, LocalDateTime from, LocalDateTime to, Pageable pageable);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.card.id = :cardId AND t.transactionType = 'CREDIT'")
    BigDecimal sumCreditAmountByCardId(@Param("cardId") Long cardId);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.card.id = :cardId AND t.transactionType = 'DEBIT'")
    BigDecimal sumDebitAmountByCardId(@Param("cardId") Long cardId);

    @Query("""
        SELECT t FROM Transaction t
        WHERE t.card.id = :cardId AND t.createdAt <= :time
        ORDER BY t.createdAt DESC
        """)
    java.util.Optional<Transaction> findLatestByCardIdAndDate(
            @Param("cardId") Long cardId,
            @Param("time") LocalDateTime time);

    Long countByCardId(Long cardId);
}
