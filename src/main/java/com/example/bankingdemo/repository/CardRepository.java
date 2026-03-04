package com.example.bankingdemo.repository;

import com.example.bankingdemo.Entity.Cards;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Cards, Long> {

    Optional<Cards> findByPnfl(String pnfl);

    Optional<Cards> findByHisobRaqam(String hisobRaqam);

    Optional<Cards> findByCustomerId_Id(Long customerId);

    Page<Cards> findByCustomerId_Id(Long customerId, Pageable pageable);

    boolean existsByHisobRaqam(String hisobRaqam);

    @Modifying
    @Query("UPDATE cards c SET c.deletedAt = CURRENT_TIMESTAMP WHERE c.id = :id")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM cards c WHERE c.id = :id AND c.deletedAt IS NULL")
    boolean existsActiveById(@Param("id") Long id);
}
