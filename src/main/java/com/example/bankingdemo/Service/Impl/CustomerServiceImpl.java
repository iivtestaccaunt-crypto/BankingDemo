package com.example.bankingdemo.Service.Impl;

import com.example.bankingdemo.Entity.Customers;
import com.example.bankingdemo.Service.AccountService;
import com.example.bankingdemo.Service.CustomerService;
import com.example.bankingdemo.dto.CustomerDto;
import com.example.bankingdemo.mapper.CustomerMapper;
import com.example.bankingdemo.repository.CustomerRepository;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private AccountService accountService;

    @Transactional
    @Override
    public CustomerDto createCustomer(CustomerDto customerDto) {
        Customers customer = customerMapper.toEntity(customerDto);
        customer = customerRepository.save(customer);

        // Optional: create default account for this customer
        // accountService.createDefaultAccount(customer.getId());

        return customerMapper.toDto(customer);
    }

    @Transactional(readOnly = true)
    @Override
    public CustomerDto getCustomerById(Long id) {
        Customers customer = customerRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return customerMapper.toDto(customer);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<CustomerDto> getAllCustomers(Pageable pageable) {
        return customerRepository.findAll(pageable)
                .map(customerMapper::toDto);
    }

    @Transactional
    @Override
    public CustomerDto updateCustomer(Long id, CustomerDto customerDto) {
        Customers existingCustomer = customerRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        existingCustomer.setFirstName(customerDto.getFirstName());
        existingCustomer.setLastName(customerDto.getLastName());
        existingCustomer.setPnfl(customerDto.getPnfl());

        existingCustomer = customerRepository.save(existingCustomer);
        return customerMapper.toDto(existingCustomer);
    }

    @Transactional
    @Override
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsActiveById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.softDeleteById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public CustomerDto getCustomerByPnfl(String pnfl) {
        Customers customer = customerRepository.findByPnfl(pnfl)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with PNFL: " + pnfl));
        return customerMapper.toDto(customer);
    }
}
