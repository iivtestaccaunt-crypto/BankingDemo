package com.example.bankingdemo.repository;

import com.example.bankingdemo.Entity.Token;
import com.example.bankingdemo.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {

    Optional<Token> findByToken(String token);

    List<Token> findByUser(User user);

    List<Token> findByUser_IdAndRevokedFalseAndExpiredFalse(Long userId);

    @Modifying
    @Query("DELETE FROM Token t WHERE t.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);
}
