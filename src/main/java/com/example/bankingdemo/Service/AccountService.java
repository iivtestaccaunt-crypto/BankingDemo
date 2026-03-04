package com.example.bankingdemo.Service;
import com.example.bankingdemo.Entity.Account;
import com.example.bankingdemo.dto.AccountDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface AccountService {

    AccountDto createAccount(AccountDto accountDto);

    AccountDto getAccountById(Long id);

    Page<AccountDto> getAccountsByCustomerId(Long customerId, Pageable pageable);

    Page<AccountDto> getAllAccounts(Pageable pageable);

    AccountDto updateAccount(Long id, AccountDto accountDto);

    void deleteAccount(Long id);

    AccountDto deposit(Long accountId, BigDecimal amount);

    AccountDto withdraw(Long accountId, BigDecimal amount);

    AccountDto transfer(Long fromAccountId, Long toAccountId, BigDecimal amount);

    Account getAccountEntityById(Long id); // For internal service use
}

