package com.example.bankingdemo.repository;

import com.example.bankingdemo.Entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Page<Account> findByCustomerId(Long customerId, Pageable pageable);

    Page<Account> findByPnfl(String pnfl, Pageable pageable);

    java.util.Optional<Account> findByPnfl(String pnfl);

    boolean existsByPnfl(String pnfl);

    @Modifying
    @Query("UPDATE account a SET a.deletedAt = CURRENT_TIMESTAMP WHERE a.id = :id")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT a FROM account a WHERE a.deletedAt IS NULL")
    Page<Account> findAllActive(Pageable pageable);

    @Query("SELECT COUNT(a) FROM account a WHERE a.deletedAt IS NULL")
    Long countActiveAccounts();

    @Modifying
    @Query("UPDATE account a SET a.deletedAt = NULL WHERE a.id = :id")
    void restoreById(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM account a WHERE a.id = :id AND a.deletedAt IS NULL")
    boolean existsActiveById(@Param("id") Long id);
}
