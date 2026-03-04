package com.example.bankingdemo.Service;

import com.example.bankingdemo.Entity.User;
import com.example.bankingdemo.dto.AccountDto;
import com.example.bankingdemo.dto.CustomerDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Transactional
@RequiredArgsConstructor
public class OnboardingService {

    private final CustomerService customerService;
    private final AccountService accountService;

    public void createCustomerAndAccount(User user) {
        CustomerDto customerDto = CustomerDto.builder()
                .pnfl(user.getPnfl())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();
        CustomerDto customer = customerService.createCustomer(customerDto);

        AccountDto accountDto = AccountDto.builder()
                .customerId(customer.getId())
                .pnfl(user.getPnfl())
                .accountHolderName(user.getFirstName() + " " + user.getLastName())
                .balance(BigDecimal.ZERO)
                .build();
        accountService.createAccount(accountDto);
    }
}
