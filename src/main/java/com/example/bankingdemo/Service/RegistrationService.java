package com.example.bankingdemo.Service;

import com.example.bankingdemo.Entity.User;
import com.example.bankingdemo.config.JwtService;
import com.example.bankingdemo.config.TokenService;
import com.example.bankingdemo.dto.AccountDto;
import com.example.bankingdemo.dto.AuthResponse;
import com.example.bankingdemo.dto.CustomerDto;
import com.example.bankingdemo.dto.RegisterRequest;
import com.example.bankingdemo.enums.Role;
import com.example.bankingdemo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class RegistrationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenService tokenService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User with this email already registered");
        }

        if (userRepository.existsByPnfl(req.getPnfl())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User with this PNFL already registered");
        }

        if (!req.getPnfl().matches("^[0-9]{14}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PNFL must contain exactly and only 14 digits");
        }

        if (!req.getEmail().matches("^[A-Za-z0-9._%+-]+@(gmail|yahoo)\\.com$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only Gmail or Yahoo emails are allowed");
        }

        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        User user = new User();
        user.setPnfl(req.getPnfl());
        user.setEmail(req.getEmail());
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setMiddleName(req.getMiddleName());
        user.setHouseNumber(req.getHouseNumber());
        user.setBirthDate(req.getBirthDate());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(Role.USER);

        user = userRepository.save(user);

        createAssociatedCustomer(user);

        String token = jwtService.generateToken(user);
        emailService.sendEmailVerification(req.getEmail(), token);

        return new AuthResponse("User registered successfully. Check your email to verify.");
    }

    @Transactional
    protected void createAssociatedCustomer(User user) {
        CustomerDto customerDto = new CustomerDto();
        customerDto.setPnfl(user.getPnfl());
        customerDto.setFirstName(user.getFirstName());
        customerDto.setLastName(user.getLastName());
        CustomerDto createdCustomer = customerService.createCustomer(customerDto);

        AccountDto accountDto = new AccountDto();
        accountDto.setCustomerId(createdCustomer.getId());
        accountDto.setPnfl(user.getPnfl());
        accountDto.setAccountHolderName(user.getFirstName() + " " + user.getLastName());
        accountDto.setBalance(BigDecimal.ZERO);
        accountService.createAccount(accountDto);
    }
}
