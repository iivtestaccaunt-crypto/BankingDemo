package com.example.bankingdemo.Service.Impl;

import com.example.bankingdemo.Entity.Account;
import com.example.bankingdemo.Entity.Cards;
import com.example.bankingdemo.Entity.Customers;
import com.example.bankingdemo.Entity.Transaction;
import com.example.bankingdemo.Service.AccountService;
import com.example.bankingdemo.Service.TransactionService;
import com.example.bankingdemo.dto.AccountDto;
import com.example.bankingdemo.mapper.AccountMapper;
import com.example.bankingdemo.repository.AccountRepository;
import com.example.bankingdemo.repository.CardRepository;
import com.example.bankingdemo.repository.CustomerRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

// ✅ FIXED: was importing org.apache.kafka.common.errors.ResourceNotFoundException
// That is a Kafka-internal class — must never be used for application-level exceptions.
// Replaced with jakarta.persistence.EntityNotFoundException (or create your own exception class).
@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final CardRepository cardRepository;
    private final AccountMapper accountMapper;
    private final TransactionService transactionService;

    public AccountServiceImpl(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            CardRepository cardRepository,
            AccountMapper accountMapper,
            TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.cardRepository = cardRepository;
        this.accountMapper = accountMapper;
        this.transactionService = transactionService;
    }

    @Transactional
    @Override
    public AccountDto createAccount(AccountDto accountDto) {
        if (accountRepository.existsByPnfl(accountDto.getPnfl())) {
            throw new IllegalArgumentException("Account with this PNFL already exists");
        }

        Account account = accountMapper.toEntity(accountDto);

        if (accountDto.getCustomerId() != null) {
            Customers customer = customerRepository.findById(accountDto.getCustomerId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Customer not found with id: " + accountDto.getCustomerId()));
            account.setCustomer(customer);
        }

        account.setBalance(BigDecimal.ZERO);
        account = accountRepository.save(account);
        return accountMapper.toDto(account);
    }

    @Transactional(readOnly = true)
    @Override
    public AccountDto getAccountById(Long id) {
        return accountMapper.toDto(getAccountEntityById(id));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AccountDto> getAccountsByCustomerId(Long customerId, Pageable pageable) {
        return accountRepository.findByCustomerId(customerId, pageable)
                .map(accountMapper::toDto);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<AccountDto> getAllAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable).map(accountMapper::toDto);
    }

    @Transactional
    @Override
    public AccountDto updateAccount(Long id, AccountDto accountDto) {
        Account account = getAccountEntityById(id);

        if (accountDto.getCustomerId() != null) {
            Customers customer = customerRepository.findById(accountDto.getCustomerId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Customer not found with id: " + accountDto.getCustomerId()));
            account.setCustomer(customer);
        }

        account.setPnfl(accountDto.getPnfl());
        account.setAccountHolderName(accountDto.getAccountHolderName());
        return accountMapper.toDto(accountRepository.save(account));
    }

    @Transactional
    @Override
    public void deleteAccount(Long id) {
        if (!accountRepository.existsActiveById(id)) {
            throw new EntityNotFoundException("Account not found with id: " + id);
        }
        accountRepository.softDeleteById(id);
    }

    @Transactional
    @Override
    public AccountDto deposit(Long accountId, BigDecimal amount) {
        Account account = getAccountEntityById(accountId);
        validateAmount(amount);

        BigDecimal oldBalance = account.getBalance();
        BigDecimal newBalance = oldBalance.add(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);

        Cards card = getCardByAccountId(accountId);
        transactionService.createTransaction(
                Transaction.builder()
                        .card(card)
                        .transactionType("CREDIT")
                        .amount(amount)
                        .balanceBefore(oldBalance)
                        .balanceAfter(newBalance)
                        .description("Deposit")
                        .build()
        );

        return accountMapper.toDto(account);
    }

    @Transactional
    @Override
    public AccountDto withdraw(Long accountId, BigDecimal amount) {
        Account account = getAccountEntityById(accountId);
        validateAmount(amount);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        BigDecimal oldBalance = account.getBalance();
        BigDecimal newBalance = oldBalance.subtract(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);

        Cards card = getCardByAccountId(accountId);
        transactionService.createTransaction(
                Transaction.builder()
                        .card(card)
                        .transactionType("DEBIT")
                        .amount(amount)
                        .balanceBefore(oldBalance)
                        .balanceAfter(newBalance)
                        .description("Withdrawal")
                        .build()
        );

        return accountMapper.toDto(account);
    }

    @Transactional
    @Override
    public AccountDto transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        if (fromAccountId == null || toAccountId == null) {
            throw new IllegalArgumentException("Both source and destination account IDs are required");
        }
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
        validateAmount(amount);

        Account fromAccount = getAccountEntityById(fromAccountId);
        Account toAccount = getAccountEntityById(toAccountId);

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        BigDecimal fromBalanceBefore = fromAccount.getBalance();
        BigDecimal toBalanceBefore = toAccount.getBalance();

        fromAccount.setBalance(fromBalanceBefore.subtract(amount));
        toAccount.setBalance(toBalanceBefore.add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Cards fromCard = getCardByAccountId(fromAccountId);
        Cards toCard = getCardByAccountId(toAccountId);

        transactionService.createTransaction(
                Transaction.builder()
                        .card(fromCard)
                        .transactionType("DEBIT")
                        .amount(amount)
                        .balanceBefore(fromBalanceBefore)
                        .balanceAfter(fromAccount.getBalance())
                        .description("Transfer to account " + toAccountId)
                        .build()
        );

        transactionService.createTransaction(
                Transaction.builder()
                        .card(toCard)
                        .transactionType("CREDIT")
                        .amount(amount)
                        .balanceBefore(toBalanceBefore)
                        .balanceAfter(toAccount.getBalance())
                        .description("Transfer from account " + fromAccountId)
                        .build()
        );

        return accountMapper.toDto(fromAccount);
    }

    @Transactional(readOnly = true)
    @Override
    public Account getAccountEntityById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account not found with id: " + id));
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    private Cards getCardByAccountId(Long accountId) {
        Account account = getAccountEntityById(accountId);
        if (account.getCustomer() == null || account.getCustomer().getId() == null) {
            throw new EntityNotFoundException("No customer associated with account id: " + accountId);
        }
        return cardRepository.findByCustomerId_Id(account.getCustomer().getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "No card found for customer id: " + account.getCustomer().getId()));
    }
}
