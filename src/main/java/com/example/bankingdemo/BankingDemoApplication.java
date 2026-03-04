package com.example.bankingdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class BankingDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingDemoApplication.class, args);
    }
}
