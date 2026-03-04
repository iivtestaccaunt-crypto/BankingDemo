package com.example.bankingdemo.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity(name = "account")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Account extends BaseEntity {

    @Column(unique = true)
    private String pnfl;

    @Column(name = "account_holder_name")
    private String accountHolderName;

    private BigDecimal balance;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customers customer;

    public Account(String pnfl, String accountHolderName, BigDecimal balance) {
        this.pnfl = pnfl;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
    }
}
