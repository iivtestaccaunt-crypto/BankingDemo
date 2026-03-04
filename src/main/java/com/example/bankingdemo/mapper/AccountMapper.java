package com.example.bankingdemo.mapper;

import com.example.bankingdemo.Entity.Account;
import com.example.bankingdemo.dto.AccountDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AccountMapper {

    public AccountDto toDto(Account account) {
        if (account == null) {
            return null;
        }
        return AccountDto.builder()
                .id(account.getId())
                .pnfl(account.getPnfl())
                .accountHolderName(account.getAccountHolderName())
                .balance(account.getBalance())
                .customerId(account.getCustomer() != null ? account.getCustomer().getId() : null)
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    public List<AccountDto> toDtoList(List<Account> accounts) {
        return accounts.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Account toEntity(AccountDto accountDto) {
        if (accountDto == null) {
            return null;
        }
        Account account = new Account();
        account.setId(accountDto.getId());
        account.setPnfl(accountDto.getPnfl());
        account.setAccountHolderName(accountDto.getAccountHolderName());
        account.setBalance(accountDto.getBalance());
        return account;
    }
}
