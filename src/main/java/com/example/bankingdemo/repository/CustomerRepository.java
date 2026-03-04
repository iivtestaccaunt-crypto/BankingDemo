package com.example.bankingdemo.repository;

import com.example.bankingdemo.Entity.Customers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customers, Long>,
        JpaSpecificationExecutor<Customers> {

    Optional<Customers> findByPnfl(String pnfl);

    boolean existsByPnfl(String pnfl);

    @Modifying
    @Query("UPDATE customers c SET c.deletedAt = CURRENT_TIMESTAMP WHERE c.id = :id")
    void softDeleteById(@Param("id") Long id);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM customers c WHERE c.id = :id AND c.deletedAt IS NULL")
    boolean existsActiveById(@Param("id") Long id);
}
