package com.example.bankingdemo.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Entity(name = "cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cards extends BaseEntity {

    @Column(nullable = false)
    private String pnfl;

    @Column(unique = true, nullable = false)
    private String hisobRaqam;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customers customerId;

    @OneToMany(mappedBy = "card", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Transaction> transactions;
}
